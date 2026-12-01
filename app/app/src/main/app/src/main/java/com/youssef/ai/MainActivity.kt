package com.youssef.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.content.Intent
import android.speech.RecognizerIntent
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var input: EditText
    private lateinit var answer: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(25, 35, 25, 25)
            setBackgroundColor(Color.rgb(12, 17, 35))
        }

        val title = TextView(this).apply {
            text = "YOUSSEF AI"
            textSize = 32f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "أنا يوسف، مساعدك الشخصي"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        input = EditText(this).apply {
            hint = "اكتب أمرك هنا..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
        }

        val send = Button(this).apply {
            text = "تنفيذ الأمر"
            setOnClickListener {
                executeCommand(input.text.toString())
            }
        }

        val voice = Button(this).apply {
            text = "🎙 تحدث مع يوسف"
            setOnClickListener { startVoice() }
        }

        answer = TextView(this).apply {
            textSize = 18f
            setTextColor(Color.GREEN)
            gravity = Gravity.CENTER
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(input)
        layout.addView(send)
        layout.addView(voice)
        layout.addView(answer)

        setContentView(layout)
    }

    private fun executeCommand(command: String) {
        when {
            command.contains("يوتيوب") -> openApp("com.google.android.youtube")
            command.contains("واتساب") -> openApp("com.whatsapp")
            command.contains("إعدادات") -> {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
            }
            else -> answer.text = "فهمت طلبك: $command\nسنضيف الذكاء الاصطناعي قريباً."
        }
    }

    private fun openApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            startActivity(intent)
            answer.text = "تم فتح التطبيق."
        } else {
            answer.text = "التطبيق غير موجود."
        }
    }

    private fun startVoice() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")

        try {
            startActivityForResult(intent, 100)
        } catch (e: Exception) {
            answer.text = "التعرف الصوتي غير متاح حالياً."
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val words = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            input.setText(words?.firstOrNull() ?: "")
        }
    }
}
