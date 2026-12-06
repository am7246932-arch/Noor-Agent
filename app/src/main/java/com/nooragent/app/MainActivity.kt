package com.nooragent.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private val gold = Color.rgb(210, 170, 75)
    private val dark = Color.rgb(20, 29, 25)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 30, 24, 30)
            setBackgroundColor(dark)
        }

        val title = TextView(this).apply {
            text = "☪ نور"
            textSize = 38f
            setTextColor(gold)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(this).apply {
            text = "رفيقك للقرآن الكريم"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(subtitle)

        addMenuButton(root, "القرآن الكريم") {
            showMessage("القرآن الكريم", "سيتم إضافة المصحف والبحث عن الآيات في الخطوات القادمة.")
        }

        addMenuButton(root, "الأحاديث النبوية") {
            showMessage("الأحاديث النبوية", "سيتم إضافة قسم الأحاديث في الخطوات القادمة.")
        }

        addMenuButton(root, "الإعدادات") {
            showMessage("الإعدادات", "تطبيق نور يعمل دون الحاجة إلى اتصال بالإنترنت.")
        }

        setContentView(root)
    }

    private fun addMenuButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 18f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(65, 90, 72))
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            65
        )
        params.setMargins(0, 14, 0, 0)
        parent.addView(button, params)
    }

    private fun showMessage(title: String, message: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("حسنًا", null)
            .show()
    }
}
