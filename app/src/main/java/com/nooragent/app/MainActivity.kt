package com.nooragent.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.text.TextWatcher
import android.text.Editable
import org.json.JSONObject

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 23, 19)
    private val panel = Color.rgb(20, 42, 34)
    private val card = Color.rgb(31, 61, 48)
    private val cardLight = Color.rgb(39, 73, 57)
    private val gold = Color.rgb(218, 181, 99)
    private val cream = Color.rgb(247, 242, 225)
    private val muted = Color.rgb(184, 197, 183)
    private val white = Color.WHITE

    private lateinit var quranTypeface: Typeface
    private lateinit var regularTypeface: Typeface

    private data class Surah(val number: Int, val name: String, val ayahs: List<String>)
    private val surahs = mutableListOf<Surah>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        quranTypeface = loadFont("fonts/amiri_quran.ttf")
        regularTypeface = loadFont("fonts/cairo_regular.ttf")
        loadQuran()
        showHome()
    }

    private fun loadFont(path: String): Typeface =
        try { Typeface.createFromAsset(assets, path) } catch (_: Exception) { Typeface.DEFAULT }

    // Quran content is bundled in the app. This screen does not use the internet.
    private fun loadQuran() {
        try {
            val raw = assets.open("quran_uthmani.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val array = JSONObject(raw).getJSONObject("data").getJSONArray("surahs")
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val verses = item.getJSONArray("ayahs")
                val text = ArrayList<String>(verses.length())
                for (j in 0 until verses.length()) text.add(verses.getJSONObject(j).getString("text"))
                surahs.add(Surah(item.getInt("number"), item.getString("name"), text))
            }
        } catch (_: Exception) {
            AlertDialog.Builder(this)
                .setTitle("تعذر فتح المصحف")
                .setMessage("ملف القرآن المحلي غير موجود أو تعذرت قراءته.")
                .setPositiveButton("حسنًا", null).show()
        }
    }

    private fun rounded(color: Int, radius: Float): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }

    private fun strokeBackground(fill: Int, stroke: Int, radius: Float): GradientDrawable =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = radius
            setStroke(dp(1), stroke)
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun screen(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(14), dp(18), dp(18))
        setBackgroundColor(bg)
        layoutDirection = View.LAYOUT_DIRECTION_RTL
    }

    private fun label(
        value: String,
        size: Float,
        color: Int = cream,
        face: Typeface = regularTypeface,
        gravityValue: Int = Gravity.CENTER
    ): TextView = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        typeface = face
        gravity = gravityValue
        textDirection = View.TEXT_DIRECTION_RTL
        setPadding(dp(5), dp(5), dp(5), dp(5))
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun makeButton(title: String, action: () -> Unit): TextView =
        TextView(this).apply {
            text = title
            textSize = 16f
            setTextColor(cream)
            typeface = regularTypeface
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = rounded(cardLight, dp(16).toFloat())
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

    private fun addHeader(parent: LinearLayout, title: String, back: Boolean = true) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        row.addView(label(title, 23f, gold, Typeface.DEFAULT_BOLD, Gravity.CENTER_VERTICAL),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (back) {
            val backView = TextView(this).apply {
                text = "‹ رجوع"
                textSize = 14f
                setTextColor(gold)
                typeface = regularTypeface
                gravity = Gravity.CENTER
                setPadding(dp(14), dp(9), dp(14), dp(9))
                background = strokeBackground(panel, cardLight, dp(14).toFloat())
                setOnClickListener { showHome() }
            }
            row.addView(backView)
        }
        parent.addView(row)
        addSpace(parent, 12)
    }

    private fun showHome() {
        val root = screen()
        root.gravity = Gravity.CENTER
        addSpace(root, 26)
        root.addView(label("☪", 42f, gold, Typeface.DEFAULT_BOLD))
        root.addView(label("نُــــور", 38f, gold, Typeface.DEFAULT_BOLD))
        root.addView(label("رفيقك للقرآن الكريم", 16f, muted))
        addSpace(root, 30)

        val welcome = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = strokeBackground(panel, cardLight, dp(22).toFloat())
        }
        welcome.addView(label("السَّلَامُ عَلَيْكُمْ", 22f, cream, quranTypeface))
        welcome.addView(label("مساحة هادئة للقراءة والذكر", 14f, muted))
        root.addView(welcome, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        addSpace(root, 22)

        homeTile(root, "القرآن الكريم", "تصفح السور واقرأ الآيات", "۞") { showSurahList() }
        homeTile(root, "الأحاديث النبوية", "سيُضاف المحتوى المحلي لاحقًا", "✦") {
            info("الأحاديث النبوية", "قسم الأحاديث لم تتم إضافته بعد.")
        }
        homeTile(root, "الإعدادات", "معلومات التطبيق", "⚙") { showSettings() }

        addSpace(root, 18)
        root.addView(label("يعمل دون اتصال بالإنترنت", 13f, muted))
        setContentView(root)
    }

    private fun homeTile(
        parent: LinearLayout, title: String, subtitle: String, symbol: String, action: () -> Unit
    ) {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(card, dp(18).toFloat())
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
        val icon = label(symbol, 27f, gold, Typeface.DEFAULT_BOLD)
        icon.background = rounded(panel, dp(14).toFloat())
        tile.addView(icon, LinearLayout.LayoutParams(dp(54), dp(54)))
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        texts.addView(label(title, 18f, cream, Typeface.DEFAULT_BOLD, Gravity.RIGHT))
        texts.addView(label(subtitle, 12f, muted, regularTypeface, Gravity.RIGHT))
        tile.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        tile.addView(label("‹", 25f, gold, Typeface.DEFAULT_BOLD))
        val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        params.bottomMargin = dp(12)
        parent.addView(tile, params)
    }

    private fun showSurahList() {
        val root = screen()
        addHeader(root, "القرآن الكريم")
        root.addView(label("اختر سورة لتبدأ القراءة", 14f, muted, regularTypeface, Gravity.RIGHT))

        val search = EditText(this).apply {
            hint = "ابحث باسم السورة أو رقمها"
            textSize = 15f
            setTextColor(cream)
            setHintTextColor(muted)
            setSingleLine(true)
            typeface = regularTypeface
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(14), dp(11), dp(14), dp(11))
            background = strokeBackground(panel, cardLight, dp(15).toFloat())
        }
        val searchParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        searchParams.topMargin = dp(12)
        searchParams.bottomMargin = dp(12)
        root.addView(search, searchParams)

        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        fun populate(query: String) {
            list.removeAllViews()
            val filtered = surahs.filter {
                it.name.contains(query.trim(), true) || it.number.toString() == query.trim()
            }
            filtered.forEach { surah ->
                val item = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    layoutDirection = View.LAYOUT_DIRECTION_RTL
                    setPadding(dp(13), dp(11), dp(13), dp(11))
                    background = rounded(card, dp(16).toFloat())
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { showSurah(surah) }
                }
                val number = label(surah.number.toString(), 15f, gold, Typeface.DEFAULT_BOLD)
                number.background = rounded(panel, dp(12).toFloat())
                item.addView(number, LinearLayout.LayoutParams(dp(42), dp(42)))
                val details = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(12), 0, 0, 0)
                }
                details.addView(label(surah.name, 17f, cream, Typeface.DEFAULT_BOLD, Gravity.RIGHT))
                details.addView(label("${surah.ayahs.size} آية", 12f, muted, regularTypeface, Gravity.RIGHT))
                item.addView(details, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                item.addView(label("‹", 24f, gold, Typeface.DEFAULT_BOLD))
                val p = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                p.bottomMargin = dp(9)
                list.addView(item, p)
            }
            if (filtered.isEmpty()) list.addView(label("لا توجد نتائج مطابقة", 15f, muted))
        }

        populate("")
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                populate(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        setContentView(root)
    }

    private fun showSurah(surah: Surah) {
        val root = screen()
        addHeader(root, surah.name)
        root.addView(label("${surah.ayahs.size} آية", 13f, muted))
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(18))
            background = rounded(panel, dp(20).toFloat())
        }
        content.addView(label(surah.name, 24f, gold, quranTypeface))
        if (surah.number != 1 && surah.number != 9) {
            content.addView(label("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", 24f, cream, quranTypeface))
        }
        val joined = surah.ayahs.mapIndexed { index, verse -> "$verse  ۞${index + 1}" }.joinToString("   ")
        content.addView(label(joined, 25f, cream, quranTypeface, Gravity.RIGHT).apply {
            setLineSpacing(dp(12).toFloat(), 1.18f)
            textIsSelectable = true
        })
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun showSettings() {
        val root = screen()
        addHeader(root, "الإعدادات")
        val infoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(panel, dp(18).toFloat())
        }
        infoCard.addView(label("وضع عدم الاتصال", 18f, gold, Typeface.DEFAULT_BOLD, Gravity.RIGHT))
        infoCard.addView(label("محتوى القرآن محفوظ داخل التطبيق، ولا يحتاج إلى اتصال بالإنترنت لعرض السور والآيات.", 15f, cream, regularTypeface, Gravity.RIGHT))
        root.addView(infoCard)
        setContentView(root)
    }

    private fun info(title: String, message: String) {
        AlertDialog.Builder(this).setTitle(title).setMessage(message)
            .setPositiveButton("حسنًا", null).show()
    }
}
