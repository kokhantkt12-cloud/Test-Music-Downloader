package com.example.mediadownloader

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.webkit.URLUtil
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var etUrl: TextInputEditText
    private lateinit var etFileName: TextInputEditText
    private lateinit var rbMp3: RadioButton
    private lateinit var btnDownload: Button
    private lateinit var btnOpenDownloads: Button
    private lateinit var tvStatus: TextView
    private lateinit var tvHistory: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etUrl = findViewById(R.id.etUrl)
        etFileName = findViewById(R.id.etFileName)
        rbMp3 = findViewById(R.id.rbMp3)
        btnDownload = findViewById(R.id.btnDownload)
        btnOpenDownloads = findViewById(R.id.btnOpenDownloads)
        tvStatus = findViewById(R.id.tvStatus)
        tvHistory = findViewById(R.id.tvHistory)

        renderHistory()

        btnDownload.setOnClickListener {
            startMediaDownload()
        }

        btnOpenDownloads.setOnClickListener {
            startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
        }
    }

    private fun startMediaDownload() {
        val url = etUrl.text?.toString()?.trim().orEmpty()
        if (url.isEmpty() || !URLUtil.isValidUrl(url)) {
            Toast.makeText(this, "မှန်ကန်သော URL တခု ထည့်ပါ", Toast.LENGTH_SHORT).show()
            return
        }

        val isMp3 = rbMp3.isChecked
        val ext = if (isMp3) "mp3" else "mp4"
        val mimeType = if (isMp3) "audio/mpeg" else "video/mp4"

        val rawName = etFileName.text?.toString()?.trim().orEmpty()
        val safeBase = if (rawName.isNotEmpty()) {
            rawName.replace(Regex("[^a-zA-Z0-9._\\- ]"), "_").trim()
        } else {
            "media_${System.currentTimeMillis()}"
        }
        val finalName = if (safeBase.endsWith(".$ext", ignoreCase = true)) safeBase else "$safeBase.$ext"

        try {
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(finalName)
                .setDescription("Downloading $ext...")
                .setMimeType(mimeType)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, finalName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)

            saveHistory(finalName)
            renderHistory()

            tvStatus.visibility = View.VISIBLE
            tvStatus.text = "Download စတင်နေပါပြီ: $finalName\nNotification bar တွင် စစ်ဆေးနိုင်ပါသည်။"
        } catch (e: Exception) {
            tvStatus.visibility = View.VISIBLE
            tvStatus.text = "အမှား: ${e.localizedMessage}"
        }
    }

    private fun saveHistory(filename: String) {
        val prefs = getSharedPreferences("media_dl_prefs", Context.MODE_PRIVATE)
        val existing = prefs.getString("history", "").orEmpty()
            .split("\n")
            .filter { it.isNotBlank() }
        val updated = (listOf(filename) + existing).take(10)
        prefs.edit().putString("history", updated.joinToString("\n")).apply()
    }

    private fun renderHistory() {
        val prefs = getSharedPreferences("media_dl_prefs", Context.MODE_PRIVATE)
        val existing = prefs.getString("history", "").orEmpty()
            .split("\n")
            .filter { it.isNotBlank() }
        tvHistory.text = if (existing.isEmpty()) {
            "Download မှတ်တမ်း မရှိသေးပါ။"
        } else {
            existing.joinToString("\n") { "• $it" }
        }
    }
}
