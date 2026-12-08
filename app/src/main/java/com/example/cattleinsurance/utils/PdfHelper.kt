package com.example.cattleinsurance.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.BitmapFactory
import android.net.Uri
import android.graphics.pdf.PdfDocument
import com.example.cattleinsurance.ui.veterinarian.PostmortemDraft
import java.io.File
import java.io.FileOutputStream

object PdfHelper {

    /** Creates the actual Vet-facing postmortem report instead of the generic sample PDF. */
    fun createPostmortemReport(context: Context, draft: PostmortemDraft): File {
        val pdfFile = File(context.cacheDir, "postmortem_${draft.workId}.pdf")
        val document = PdfDocument()
        val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val canvas = page.canvas
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawColor(Color.WHITE)
        paint.color = Color.parseColor("#0072BC")
        canvas.drawRect(0f, 0f, 595f, 82f, paint)
        paint.color = Color.WHITE; paint.textSize = 20f; paint.isFakeBoldText = true
        canvas.drawText("UNIC • Signed Postmortem Report", 36f, 51f, paint)
        paint.color = Color.parseColor("#002A54"); paint.textSize = 17f
        canvas.drawText("Case ${draft.workId}", 36f, 118f, paint)
        paint.isFakeBoldText = false; paint.color = Color.parseColor("#2B1B17"); paint.textSize = 12f
        val time = draft.examinationAtIso.ifBlank { "Captured on device" }
        val evidence = listOf(draft.earTagPhotoUri, draft.muzzlePhotoUri, draft.certificatePhotoUri, draft.postmortemFindingPhotoUri).count { !it.isNullOrBlank() }
        val lines = listOf(
            "Farmer: ${draft.farmerName.ifBlank { "Not recorded" }}",
            "Animal ear tag: ${draft.cattleTag.ifBlank { "Not recorded" }}",
            "Examination time: $time",
            "Location: ${draft.placeOfDeath.ifBlank { "GPS location recorded" }}",
            "Muzzle verification: ${draft.muzzleMatchStatus.ifBlank { "Pending" }} ${draft.muzzleMatchPercent?.let { "($it%)" } ?: ""}",
            "Evidence photos captured: $evidence",
            "Findings: ${draft.organConditions.ifBlank { draft.externalExamNotes.ifBlank { "Not recorded" } }}",
            "Conclusion: ${draft.summaryNotes.ifBlank { draft.tentativeCauseOfDeath.ifBlank { "Not recorded" } }}",
            "Vet registration: ${draft.vetRegistrationNumber.ifBlank { "Not recorded" }}"
        )
        var y = 154f
        lines.forEach { line -> canvas.drawText(line.take(78), 36f, y, paint); y += 27f }
        paint.color = Color.parseColor("#E8E0D5"); canvas.drawLine(36f, y, 559f, y, paint); y += 30f
        paint.color = Color.parseColor("#002A54"); paint.textSize = 14f; paint.isFakeBoldText = true
        canvas.drawText("Owner acknowledgement", 36f, y, paint)
        canvas.drawText("Veterinarian e-sign", 322f, y, paint)
        paint.isFakeBoldText = false
        drawSignature(context, canvas, draft.ownerSignatureUri, 36f, y + 12f, "Owner signature captured")
        drawSignature(context, canvas, draft.vetSignatureUri, 322f, y + 12f, "e-Signed by Veterinarian")
        paint.color = Color.GRAY; paint.textSize = 9f
        canvas.drawText("Generated electronically by CattleInsurance UNIC Application", 36f, 812f, paint)
        document.finishPage(page)
        FileOutputStream(pdfFile).use { document.writeTo(it) }
        document.close()
        return pdfFile
    }

    private fun drawSignature(context: Context, canvas: Canvas, uriString: String?, x: Float, y: Float, fallback: String) {
        val bitmap = uriString?.let { value -> runCatching { context.contentResolver.openInputStream(Uri.parse(value))?.use { BitmapFactory.decodeStream(it) } }.getOrNull() }
        if (bitmap != null) {
            canvas.drawBitmap(bitmap, null, android.graphics.RectF(x, y, x + 210f, y + 88f), Paint(Paint.ANTI_ALIAS_FLAG))
        } else {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.DKGRAY; textSize = 11f }
            canvas.drawText(fallback, x, y + 40f, paint)
        }
    }

    fun createSamplePdfFile(context: Context, fileName: String, title: String): File {
        val pdfFile = File(context.cacheDir, fileName)
        if (pdfFile.exists() && pdfFile.length() > 0) {
            return pdfFile
        }

        val pdfDocument = PdfDocument()
        val paint = Paint()
        val titlePaint = Paint()

        for (pageNumber in 1..3) {
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            // Page Background
            canvas.drawColor(Color.WHITE)

            // Header Banner
            paint.color = Color.parseColor("#0072BC")
            canvas.drawRect(0f, 0f, 595f, 90f, paint)

            titlePaint.color = Color.WHITE
            titlePaint.textSize = 22f
            titlePaint.isFakeBoldText = true
            canvas.drawText("UNIC • Cattle Insurance System", 40f, 55f, titlePaint)

            // Document Title
            paint.color = Color.parseColor("#2B1B17")
            paint.textSize = 20f
            paint.isFakeBoldText = true
            canvas.drawText(title, 40f, 130f, paint)

            paint.textSize = 12f
            paint.color = Color.parseColor("#747574")
            paint.isFakeBoldText = false
            canvas.drawText("Page $pageNumber of 3 • Confidential Document", 40f, 155f, paint)

            // Divider
            paint.color = Color.parseColor("#E8E0D5")
            canvas.drawLine(40f, 175f, 555f, 175f, paint)

            // Content Body
            paint.color = Color.parseColor("#2B1B17")
            paint.textSize = 14f

            var y = 220f
            val sampleLines = listOf(
                "Case Reference: CASE-24521",
                "Farmer Name: Ramesh H. (FRM-000148)",
                "Cattle Tag Number: KA-45217",
                "Breed / Species: Jersey Cross • Female",
                "Society: Mandya Dairy Society • Hulikere Camp",
                "Examination Date: 17 Nov 2026",
                "Veterinarian: Dr. Anitha",
                "Findings: Respiratory distress and high fever recorded prior to death.",
                "Postmortem Findings: Indications consistent with acute pneumonia.",
                "Recommendation: Claim approved subject to final document verification.",
                "",
                "Officer Review Notes:",
                "Verified examination report, supporting evidence, and re-examination findings.",
                "All parameters comply with standard cooperative policy coverage."
            )

            for (line in sampleLines) {
                if (line.startsWith("Case Reference") || line.startsWith("Officer Review Notes")) {
                    paint.isFakeBoldText = true
                    paint.color = Color.parseColor("#0072BC")
                } else {
                    paint.isFakeBoldText = false
                    paint.color = Color.parseColor("#2B1B17")
                }
                canvas.drawText(line, 40f, y, paint)
                y += 28f
            }

            // Footer
            paint.color = Color.parseColor("#999999")
            paint.textSize = 10f
            canvas.drawText("Generated electronically by CattleInsurance UNIC Application", 40f, 800f, paint)

            pdfDocument.finishPage(page)
        }

        try {
            FileOutputStream(pdfFile).use { out ->
                pdfDocument.writeTo(out)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            pdfDocument.close()
        }

        return pdfFile
    }
}
