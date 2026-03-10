package com.example.expensetracker

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

import android.content.ContentValues
import android.os.Environment
import android.provider.MediaStore

import android.os.Build
import java.util.Locale

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import androidx.core.app.NotificationCompat

object ExportUtils {

    // --- CSV EXPORT ---
    fun createCSV(context: Context, expenses: List<Expense>): Uri? {
        val fileName = "TempReport_Csv.csv"
        val file = File(context.cacheDir, fileName)

        // Delete existing file to ensure we start fresh
        if (file.exists()) file.delete()

        return try {
            // Use a BufferedWriter for better performance with loops
            val writer = File(context.cacheDir, fileName).bufferedWriter()




            // Header Row
            writer.write("DATE,TITLE,CURRENCY,AMOUNT,CATEGORY,NOTES")
            writer.newLine()
            writer.newLine()


            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            expenses.forEach { exp ->
                // Sanitize notes: remove commas and newlines so they don't break CSV structure
                val cleanNote = exp.notes.replace(",", ";").replace("\n", " ")
                val line = "${sdf.format(Date(exp.date))},${exp.title},${exp.currency},${exp.amount},${exp.category},$cleanNote"
                writer.write(line)
                writer.newLine()
            }

            writer.flush()
            writer.close()
            FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // --- PDF EXPORT ---
    fun createPDF(context: Context, expenses: List<Expense>): Uri? {
        val sdf = SimpleDateFormat("dd MMM yyyy  hh:mm a", Locale.getDefault())
        val fileName = "TempReport_Pdf.pdf"
        val file = File(context.cacheDir, fileName)
        val pdfDocument = PdfDocument()
        val paint = Paint()

        // Standard A4 Size (595 x 842 points)
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        // 1. Title & Header
        paint.color = Color.BLACK
        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText("Expense Report", 40f, 60f, paint)

        paint.textSize = 10f
        paint.isFakeBoldText = false
        paint.color = Color.GRAY
        canvas.drawText("Generated on: ${sdf.format(Date())}", 40f, 80f, paint)

        // 2. Table Headers
        var yPos = 100f
        paint.color = Color.BLACK
        paint.isFakeBoldText = true
        paint.textSize = 8f

        canvas.drawText("DATE", 30f, yPos, paint)        // Col 1
        canvas.drawText("TITLE", 125f, yPos, paint)       // Col 2
        canvas.drawText("CURRENCY", 215f, yPos, paint)        // Col 3
        canvas.drawText("AMOUNT", 265f, yPos, paint)      // Col 4
        canvas.drawText("CATEGORY", 335f, yPos, paint)    // Col 5
        canvas.drawText("NOTES", 435f, yPos, paint)


        canvas.drawLine(30f, yPos + 5, 565f, yPos + 5, paint)

        // Table Data
        paint.isFakeBoldText = false
        yPos += 20f

        expenses.forEach { exp ->
            if (yPos < 780) {
                paint.color = Color.BLACK

                // 1. Date (with 12hr time)
                canvas.drawText(sdf.format(Date(exp.date)), 30f, yPos, paint)

                // 2. Title
                canvas.drawText(exp.title.take(15), 125f, yPos, paint)

                // 3. Currency
                canvas.drawText(exp.currency, 215f, yPos, paint)

                // 4. Amount
                canvas.drawText(String.format(java.util.Locale.US, "%.2f", exp.amount), 265f, yPos, paint)

                // 5. Category
                canvas.drawText(exp.category.take(15), 335f, yPos, paint)

                // 6. Notes (Gray color for better visual hierarchy)
                paint.color = Color.DKGRAY
                val noteDisplay = if (exp.notes.isEmpty()) "-" else exp.notes.take(25)
                canvas.drawText(noteDisplay, 435f, yPos, paint)

                yPos += 20f
            }
        }

        // 4. Totals Summary
        yPos += 20f
        canvas.drawLine(30f, yPos, 565f, yPos, paint)
        yPos += 25f

        paint.color = Color.BLACK
        paint.isFakeBoldText = true
        canvas.drawText("Total Summary by Currency:", 30f, yPos, paint)
        yPos += 15f
        paint.isFakeBoldText = false

        // Calculate totals for each currency used
        expenses.groupBy { it.currency }.forEach { (curr, list) ->
            val total = list.sumOf { it.amount }
            canvas.drawText("$curr: ${String.format(java.util.Locale.US, "%.2f", total)}", 40f, yPos, paint)
            yPos += 15f
        }

        pdfDocument.finishPage(page)

        return try {
            //val file = File(context.cacheDir, "Expense_Report.pdf")
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream) // This writes the data to the disk
            outputStream.flush()             // Ensure all bytes are pushed out
            outputStream.close()
            pdfDocument.close()              // Always close to release memory
            FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        } catch (e: Exception) {
            pdfDocument.close()
            null
        }
    }

    // --- SHARE LOGIC ---
    fun shareFile(context: Context, cacheFile: File, preferredName: String, mimeType: String) {
        try {
            // Create a new file in cache with the preferred name
            val renamedFile = File(context.cacheDir, preferredName)
            cacheFile.copyTo(renamedFile, overwrite = true)

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", renamedFile)

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, preferredName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Report"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun viewFile(context: Context, cacheFile: File, preferredName: String, mimeType: String) {
        try {
            // Create a new file in cache with the preferred name
            val renamedFile = File(context.cacheDir, preferredName)
            cacheFile.copyTo(renamedFile, overwrite = true)

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", renamedFile)

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Open $preferredName"))
        } catch (e: Exception) {
            android.widget.Toast.makeText(context, "No app found to open this file", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    fun downloadFile(context: Context, file: File, fileName: String, mimeType: String) {
        // 1. Initialize and USE the variable to clear the warning
        val appContext = context.applicationContext

        // Safety check: Don't process if file is empty
        if (!file.exists() || file.length() == 0L) {
            android.widget.Toast.makeText(appContext, "Error: File is empty", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        val resolver = appContext.contentResolver // Use appContext here

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            // Use the resolver derived from appContext
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            uri?.let { destUri ->
                resolver.openOutputStream(destUri)?.use { output ->
                    file.inputStream().use { input -> input.copyTo(output) }
                }
                showDownloadNotification(appContext, destUri, fileName, mimeType)
            }
        } else {
            // Fallback for older APIs
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val destinationFile = File(downloadsDir, fileName)
            file.copyTo(destinationFile, overwrite = true)
            val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.provider", destinationFile)
            showDownloadNotification(appContext, uri, fileName, mimeType)
        }
    }

    private fun showDownloadNotification(context: Context, uri: Uri, fileName: String, mimeType: String) {
        val channelId = "download_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Downloads", NotificationManager.IMPORTANCE_DEFAULT)
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("Download Complete")
            .setContentText(fileName)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}