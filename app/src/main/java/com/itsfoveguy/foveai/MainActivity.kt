package com.itsfoveguy.foveai

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var prompt: EditText
    private lateinit var endpoint: EditText
    private lateinit var status: TextView
    private lateinit var startButton: Button

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun text(s: String, size: Float, color: Int) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color)
    }
    private fun add(root: LinearLayout, view: android.view.View, height: Int = -2) {
        root.addView(view, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(32), dp(24), dp(24))
            setBackgroundColor(0xFF101318.toInt())
        }
        add(root, text("FOVE AI", 30f, 0xFFFF9B45.toInt()).apply { gravity = Gravity.CENTER })
        add(root, text("Your phone assistant", 16f, 0xFFFFFFFF.toInt()).apply { gravity = Gravity.CENTER })
        endpoint = EditText(this).apply {
            hint = "Backend URL (https://…)"
            setSingleLine(true)
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFFAAAAAA.toInt())
            setText(getPreferences(MODE_PRIVATE).getString("backend_url", ""))
        }
        add(root, endpoint)
        prompt = EditText(this).apply {
            hint = "Tell Fove what you want to do…"
            minLines = 3
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFFAAAAAA.toInt())
        }
        add(root, prompt)
        add(root, Button(this).apply {
            text = "SPEAK A TASK"
            setOnClickListener {
                try {
                    val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    }
                    startActivityForResult(i, 10)
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Speech recognition unavailable", Toast.LENGTH_LONG).show()
                }
            }
        })
        status = text("Enter your hosted backend URL, then send a task.", 14f, 0xFFCBD5E1.toInt())
        status.setPadding(0, dp(12), 0, dp(12))
        add(root, status)
        startButton = Button(this).apply {
            text = "ASK FOVE"
            setOnClickListener { askFove() }
        }
        add(root, startButton)
        add(root, Button(this).apply {
            text = "STOP"
            setOnClickListener { status.text = "Stopped. No phone actions are running."; startButton.isEnabled = true }
        })
        setContentView(root)
    }

    private fun askFove() {
        val base = endpoint.text.toString().trim().trimEnd('/')
        val task = prompt.text.toString().trim()
        if (!base.startsWith("https://")) {
            status.text = "Add your deployed HTTPS backend URL first."
            return
        }
        if (task.isBlank()) {
            status.text = "Type or speak a task first."
            return
        }
        getPreferences(MODE_PRIVATE).edit().putString("backend_url", base).apply()
        startButton.isEnabled = false
        status.text = "Fove is thinking…"
        thread {
            var result = ""
            try {
                val conn = (URL("$base/plan").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 20000
                    readTimeout = 60000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
                conn.outputStream.use { it.write(JSONObject().put("task", task).toString().toByteArray(Charsets.UTF_8)) }
                val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val body = stream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                if (conn.responseCode in 200..299) result = json.optString("message", "No response from AI.")
                else result = "Backend error: " + json.optString("detail", "HTTP " + conn.responseCode)
                conn.disconnect()
            } catch (e: Exception) {
                result = "Connection failed: " + (e.message ?: "Unknown error")
            }
            runOnUiThread {
                status.text = result
                startButton.isEnabled = true
            }
        }
    }

    @Deprecated("Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 10 && resultCode == RESULT_OK) {
            prompt.setText(data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty())
        }
    }
}
