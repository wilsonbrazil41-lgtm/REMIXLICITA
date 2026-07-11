package com.example.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {
    fun generateProposalPdf(context: Context, bidTitle: String, content: String): Uri? {
        val pdfDocument = PdfDocument()
        
        // Define standard A4 page size: 595 x 842 points
        val pageWidth = 595
        val pageHeight = 842
        val margin = 54 // 0.75 inch margins
        val contentWidth = pageWidth - (2 * margin)
        val contentHeight = pageHeight - (2 * margin)
        
        // Setup typography paints
        val textPaint = TextPaint().apply {
            color = Color.DKGRAY
            textSize = 11f
            isAntiAlias = true
        }
        
        // Let's create an elegant, multi-page layout from the content
        val staticLayout = @Suppress("DEPRECATION") StaticLayout(
            content,
            textPaint,
            contentWidth,
            Layout.Alignment.ALIGN_NORMAL,
            1.2f,
            0f,
            true
        )

        val totalHeight = staticLayout.height
        var yOffset = 0
        var pageNumber = 1
        
        while (yOffset < totalHeight) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            
            canvas.save()
            // Translate the canvas to draw the correct slice of content
            canvas.translate(margin.toFloat(), margin.toFloat() - yOffset)
            // Clip so drawing is contained in the page margins
            canvas.clipRect(0f, yOffset.toFloat(), contentWidth.toFloat(), (yOffset + contentHeight).toFloat())
            
            staticLayout.draw(canvas)
            canvas.restore()
            
            // Draw a header and footer for professional touch
            val borderPaint = Paint().apply {
                color = Color.LTGRAY
                strokeWidth = 0.5f
                style = Paint.Style.STROKE
            }
            // Thin border around content
            canvas.drawRect(
                (margin - 10).toFloat(),
                (margin - 10).toFloat(),
                (pageWidth - margin + 10).toFloat(),
                (pageHeight - margin + 10).toFloat(),
                borderPaint
            )

            // Header line
            canvas.drawLine(
                (margin - 10).toFloat(),
                (margin + 15).toFloat(),
                (pageWidth - margin + 10).toFloat(),
                (margin + 15).toFloat(),
                borderPaint
            )

            // Header Text
            val headerPaint = Paint().apply {
                color = Color.GRAY
                textSize = 8f
                isAntiAlias = true
            }
            canvas.drawText("PROPOSTA GERADA POR LICITAIA PRO", margin.toFloat(), (margin).toFloat(), headerPaint)

            // Footer line
            canvas.drawLine(
                (margin - 10).toFloat(),
                (pageHeight - margin - 15).toFloat(),
                (pageWidth - margin + 10).toFloat(),
                (pageHeight - margin - 15).toFloat(),
                borderPaint
            )

            // Footer Page Number
            val footerPaint = Paint().apply {
                color = Color.GRAY
                textSize = 8f
                isAntiAlias = true
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(
                "Página $pageNumber de ${Math.max(1, (totalHeight + contentHeight - 1) / contentHeight)}",
                (pageWidth - margin).toFloat(),
                (pageHeight - margin - 2).toFloat(),
                footerPaint
            )
            
            pdfDocument.finishPage(page)
            
            yOffset += contentHeight
            pageNumber++
        }
        
        // Name formatting
        val cleanTitle = bidTitle.replace("[^a-zA-Z0-9]".toRegex(), "_")
        val fileName = "Proposta_${cleanTitle}_${System.currentTimeMillis()}.pdf"
        var uri: Uri? = null
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { outputStream ->
                        pdfDocument.writeTo(outputStream)
                    }
                }
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) {
                    downloadsDir.mkdirs()
                }
                val file = File(downloadsDir, fileName)
                FileOutputStream(file).use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                }
                uri = Uri.fromFile(file)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            try {
                val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
                FileOutputStream(file).use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                }
                uri = Uri.fromFile(file)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        } finally {
            pdfDocument.close()
        }
        
        return uri
    }
}
