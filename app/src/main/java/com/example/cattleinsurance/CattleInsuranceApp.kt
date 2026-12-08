package com.example.cattleinsurance

import android.app.Application
import com.example.cattleinsurance.network.RetrofitInstance

class CattleInsuranceApp : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitInstance.init(this)
    }
}
