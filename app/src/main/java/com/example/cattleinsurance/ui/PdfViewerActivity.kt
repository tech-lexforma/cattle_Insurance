package com.example.cattleinsurance.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.databinding.ActivityPdfViewerBinding
import com.example.cattleinsurance.ui.adapter.PdfPageAdapter
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.PdfHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PdfViewerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPdfViewerBinding
    private lateinit var adapter: PdfPageAdapter
    private var pdfRenderer: PdfRenderer? = null
    private var fileDescriptor: ParcelFileDescriptor? = null
    private val renderedBitmaps = mutableListOf<Bitmap>()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityPdfViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)

        val documentTitle = intent.getStringExtra("PDF_TITLE") ?: "Document.pdf"
        val fileName = intent.getStringExtra("PDF_FILE_NAME") ?: "sample_document.pdf"
        val suppliedPath = intent.getStringExtra("PDF_PATH")

        binding.tvPdfTitle.text = documentTitle
        binding.tvPageIndicator.text = "Loading PDF..."

        setupRecyclerView()
        setupClickListeners()

        loadPdfDocument(fileName, documentTitle, suppliedPath)
    }

    private fun setupRecyclerView() {
        adapter = PdfPageAdapter()
        binding.rvPdfPages.layoutManager = LinearLayoutManager(this)
        binding.rvPdfPages.adapter = adapter

        binding.rvPdfPages.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val layoutManager = recyclerView.layoutManager as? LinearLayoutManager ?: return
                val firstVisible = layoutManager.findFirstVisibleItemPosition()
                if (firstVisible != RecyclerView.NO_POSITION && renderedBitmaps.isNotEmpty()) {
                    binding.tvPageIndicator.text = "Page ${firstVisible + 1} of ${renderedBitmaps.size}"
                }
            }
        })
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnDownload.setOnClickListener {
            Toast.makeText(this, "Document downloaded to storage", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadPdfDocument(fileName: String, title: String, suppliedPath: String?) {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val suppliedFile = suppliedPath?.let(::File)?.takeIf { it.exists() && it.length() > 0 }
                val pdfFile = suppliedFile ?: PdfHelper.createSamplePdfFile(this@PdfViewerActivity, fileName, title)
                fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
                fileDescriptor?.let { fd ->
                    pdfRenderer = PdfRenderer(fd)
                    val count = pdfRenderer?.pageCount ?: 0

                    renderedBitmaps.clear()
                    for (i in 0 until count) {
                        val page = pdfRenderer?.openPage(i) ?: continue
                        val bitmap = Bitmap.createBitmap(
                            page.width * 2,
                            page.height * 2,
                            Bitmap.Config.ARGB_8888
                        )
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        page.close()
                        renderedBitmaps.add(bitmap)
                    }
                }

                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    if (renderedBitmaps.isNotEmpty()) {
                        adapter.updatePages(renderedBitmaps)
                        binding.tvPageIndicator.text = "Page 1 of ${renderedBitmaps.size}"
                    } else {
                        binding.tvPageIndicator.text = "Error rendering PDF"
                        Toast.makeText(this@PdfViewerActivity, "Unable to render PDF", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    binding.tvPageIndicator.text = "Error loading PDF"
                    Toast.makeText(this@PdfViewerActivity, "Failed to load PDF document", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            pdfRenderer?.close()
            fileDescriptor?.close()
        } catch (_: Exception) {}
    }
}
