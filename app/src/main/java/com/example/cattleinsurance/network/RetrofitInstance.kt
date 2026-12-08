package com.example.cattleinsurance.network

import android.content.Context
import android.util.Log
import com.example.cattleinsurance.BuildConfig
import com.example.cattleinsurance.utils.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private const val SESSION_EXPIRED_HEADER = "X-Session-Expired"

    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun getAppContext(): Context? = appContext

    fun getSessionToken(): String? {
        val ctx = appContext ?: return null
        return SessionManager(ctx).getAccessToken()
    }

    private val headerInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val urlPath = originalRequest.url.encodedPath

        val isAuthEndpoint = urlPath.contains("login") || urlPath.contains("register")

        val ctx = appContext
        val langCode = ctx
            ?.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            ?.getString("selected_language_code", "en") ?: "en"

        val sessionManager = if (ctx != null) SessionManager(ctx) else null
        val rawToken = sessionManager?.getAccessToken()
        val token = rawToken
            ?.trim()
            ?.replace(Regex("^Bearer\\s+", RegexOption.IGNORE_CASE), "")

        Log.d("RetrofitInstance", "Executing ${originalRequest.url}")

        val builder = originalRequest.newBuilder()
            .header("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
            .header("Accept-Language", langCode)
            .removeHeader("Authorization")

        // Retrofit supplies the multipart boundary for camera/gallery/document
        // uploads. Overwriting it as application/json makes the server reject
        // the file after a local image preview has already been displayed.
        if (originalRequest.body?.contentType() == null) {
            builder.header("Content-Type", "application/json")
        }

        // Supabase's gateway requires a bearer API key for unauthenticated
        // login/register calls.  Once the user has logged in, edge functions
        // receive the app-issued JWT in this same standard header.
        if (isAuthEndpoint) {
            builder.header("Authorization", "Bearer ${BuildConfig.SUPABASE_PUBLISHABLE_KEY}")
        } else if (!token.isNullOrBlank()) {
            if (com.example.cattleinsurance.utils.JwtUtils.validateAndLogToken(token)) {
                builder.header("Authorization", "Bearer $token")
            } else {
                sessionManager?.logout()
                builder.header(SESSION_EXPIRED_HEADER, "true")
                Log.w("RetrofitInstance", "Expired or malformed session cleared before API request.")
            }
        }

        val response = chain.proceed(builder.build())
        if (!isAuthEndpoint && response.code == 401) {
            // Do not erase the whole local session for an arbitrary protected
            // request. A 401 can also mean that a case/action is no longer
            // allowed. Session bootstrap is the authoritative place that
            // determines whether the access token has truly expired.
            return@Interceptor response.newBuilder()
                .header(SESSION_EXPIRED_HEADER, "true")
                .build()
        }
        response
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
    }

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor(headerInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiInterface: ApiInterface by lazy {
        retrofit.create(ApiInterface::class.java)
    }
}
