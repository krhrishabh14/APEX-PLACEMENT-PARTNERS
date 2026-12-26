package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ResumePdfExporter {

    fun exportResumeToPdf(
        context: Context,
        fullName: String,
        designation: String = "",
        email: String,
        phone: String,
        location: String,
        openToRelocate: Boolean = true,
        links: String = "",
        summary: String,
        experience: String,
        education: String,
        skills: String,
        projects: String = "",
        certifications: String = "",
        achievements: String = "",
        interests: String = "",
        targetRole: String = "",
        templateStyle: String = "FAANG Standard",
        optimizedResult: String? = null
    ) {
        try {
            val pdfDocument = PdfDocument()
            // Standard A4 dimensions in points (72 points per inch)
            val pageWidth = 595
            val pageHeight = 842
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            // Fill page background with clean paper white
            val bgPaint = Paint().apply {
                color = Color.WHITE
                style = Paint.Style.FILL
            }
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

            val margin = 36f
            var currentY = margin
            val contentWidth = pageWidth - (margin * 2)

            val nameDisplay = fullName.ifBlank { "Candidate Name" }
            val designationDisplay = designation.ifBlank { targetRole.ifBlank { "Target Placement Role" } }
            val emailDisplay = email.ifBlank { "candidate@example.com" }
            val phoneDisplay = phone.ifBlank { "+1 (555) 019-2834" }
            val relocateBadge = if (openToRelocate) " • [Open to Relocate]" else ""
            val locationDisplay = "${location.ifBlank { "Location" }}$relocateBadge"

            val primaryColor = when (templateStyle) {
                "Modern Tech" -> Color.parseColor("#0F172A") // Navy
                "Executive Minimal" -> Color.parseColor("#111827") // Charcoal
                else -> Color.parseColor("#1E293B") // FAANG Dark Slate
            }

            val accentColor = when (templateStyle) {
                "Modern Tech" -> Color.parseColor("#0284C7") // Bright Cyan Blue
                "Executive Minimal" -> Color.parseColor("#0D9488") // Teal
                else -> Color.parseColor("#D97706") // Gold Amber
            }

            // Header Paint
            val titlePaint = TextPaint().apply {
                color = primaryColor
                textSize = 20f
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            val subTitlePaint = TextPaint().apply {
                color = accentColor
                textSize = 12f
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            val contactPaint = TextPaint().apply {
                color = Color.parseColor("#475569")
                textSize = 10f
                isAntiAlias = true
            }

            val sectionHeaderPaint = TextPaint().apply {
                color = accentColor
                textSize = 11f
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            val bodyPaint = TextPaint().apply {
                color = Color.parseColor("#1E293B")
                textSize = 10f
                isAntiAlias = true
            }

            val linePaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                strokeWidth = 1f
            }

            // Draw Header based on style
            if (templateStyle == "FAANG Standard") {
                // Centered header
                titlePaint.textAlign = Paint.Align.CENTER
                subTitlePaint.textAlign = Paint.Align.CENTER
                contactPaint.textAlign = Paint.Align.CENTER

                canvas.drawText(nameDisplay, pageWidth / 2f, currentY + 16f, titlePaint)
                currentY += 24f

                canvas.drawText(designationDisplay.uppercase(), pageWidth / 2f, currentY + 12f, subTitlePaint)
                currentY += 18f

                canvas.drawText("$emailDisplay  |  $phoneDisplay  |  $locationDisplay", pageWidth / 2f, currentY + 10f, contactPaint)
                currentY += 18f

                if (links.isNotBlank()) {
                    canvas.drawText(links, pageWidth / 2f, currentY + 10f, contactPaint)
                    currentY += 18f
                }

                titlePaint.textAlign = Paint.Align.LEFT
                subTitlePaint.textAlign = Paint.Align.LEFT
                contactPaint.textAlign = Paint.Align.LEFT
            } else {
                // Left aligned header
                canvas.drawText(nameDisplay, margin, currentY + 16f, titlePaint)
                currentY += 24f

                canvas.drawText(designationDisplay, margin, currentY + 12f, subTitlePaint)
                currentY += 18f

                canvas.drawText("$emailDisplay • $phoneDisplay • $locationDisplay", margin, currentY + 10f, contactPaint)
                currentY += 18f

                if (links.isNotBlank()) {
                    canvas.drawText(links, margin, currentY + 10f, contactPaint)
                    currentY += 18f
                }
            }

            // Horizontal Divider Line
            canvas.drawLine(margin, currentY, pageWidth - margin, currentY, linePaint)
            currentY += 14f

            fun drawSection(title: String, content: String) {
                if (content.isBlank() || currentY > pageHeight - margin - 30) return

                canvas.drawText(title.uppercase(), margin, currentY + 10f, sectionHeaderPaint)
                currentY += 16f

                val layout = StaticLayout.Builder.obtain(
                    content,
                    0,
                    content.length,
                    bodyPaint,
                    contentWidth.toInt()
                )
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2f, 1f)
                    .setIncludePad(false)
                    .build()

                canvas.save()
                canvas.translate(margin, currentY)
                layout.draw(canvas)
                canvas.restore()

                currentY += layout.height + 12f
            }

            // Summary Section
            if (summary.isNotBlank()) {
                drawSection("Executive Summary", summary)
            }

            // Experience Section (use optimized if available, else experience)
            val expContent = if (!optimizedResult.isNullOrBlank()) {
                "AI ATS OPTIMIZED EXPERIENCE & REFRAMED IMPACT METRICS:\n" + optimizedResult
            } else {
                experience
            }
            if (expContent.isNotBlank()) {
                drawSection("Work Experience & Impact Metrics", expContent)
            }

            // Education Section
            if (education.isNotBlank()) {
                drawSection("Education & Qualifications", education)
            }

            // Skills Section
            if (skills.isNotBlank()) {
                drawSection("Core Technical Skills", skills)
            }

            // Projects Section
            if (projects.isNotBlank()) {
                drawSection("Key Projects & Impact", projects)
            }

            // Certifications Section
            if (certifications.isNotBlank()) {
                drawSection("Certifications", certifications)
            }

            // Achievements Section
            if (achievements.isNotBlank()) {
                drawSection("Key Achievements & Honors", achievements)
            }

            // Interests Section
            if (interests.isNotBlank()) {
                drawSection("Interests & Activities", interests)
            }

            pdfDocument.finishPage(page)

            // Save PDF to cache directory
            val sanitizedFileName = "Resume_${fullName.replace("\\s+".toRegex(), "_").ifBlank { "Export" }}.pdf"
            val pdfFile = File(context.cacheDir, sanitizedFileName)
            val outputStream = FileOutputStream(pdfFile)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.close()

            // Launch FileProvider intent to view/share PDF
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "$nameDisplay - Resume Document")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooserIntent = Intent.createChooser(shareIntent, "Export Resume PDF").apply {
                putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(viewIntent))
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(chooserIntent)
            Toast.makeText(context, "Exported Resume to PDF successfully!", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to generate PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }
}
