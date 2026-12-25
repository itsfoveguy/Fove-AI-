package com.itsfoveguy.foveai

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var prompt: EditText
    private lateinit var status: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 40, 28, 28)
            setBackgroundColor(0xFF101318.toInt())
        }
        fun label(s: String, size: Float, color: Int) = TextView(this).apply {
            text=s; textSize=size; setTextColor(color)
        }
        root.addView(label("FOVE AI",30f,0xFFFF9B45.toInt()).apply { gravity=Gravity.CENTER })
        root.addView(label("Your phone assistant",16f,0xFFFFFFFF.toInt()).apply { gravity=Gravity.CENTER })
        prompt=EditText(this).apply {
            hint="Tell Fove what you want to do…"; minLines=3
            setTextColor(0xFFFFFFFF.toInt()); setHintTextColor(0xFFAAAAAA.toInt())
        }
        root.addView(prompt)
        root.addView(Button(this).apply {
            text="Speak a task"
            setOnClickListener {
                try {
                    val i=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.getDefault())
                    }
                    startActivityForResult(i,10)
                } catch (_:Exception) { Toast.makeText(this@MainActivity,"Speech recognition unavailable",Toast.LENGTH_LONG).show() }
            }
        })
        status=label("Ready. AI planning and phone automation are not connected yet.",14f,0xFFCBD5E1.toInt())
        root.addView(status)
        root.addView(Button(this).apply { text="Start"; setOnClickListener {
            status.text="AI backend is not connected yet."
        }})
        root.addView(Button(this).apply { text="STOP"; setOnClickListener { status.text="Stopped." }})
        setContentView(root)
    }
    @Deprecated("Android compatibility")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if(requestCode==10 && resultCode==RESULT_OK) {
            prompt.setText(data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty())
        }
    }
}
