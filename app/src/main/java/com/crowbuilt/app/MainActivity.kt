package com.crowbuilt.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private val screens = listOf("الرئيسية", "إضافة", "بحث وإحصائيات")
    private var screen = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(CrowDesign.bg); setPadding(36, 48, 36, 36)
            CrowDesign.rtl(this)
        }
        root.addView(TextView(this).apply {
            text = "كاشف الكذب"; textSize = 30f; typeface = CrowDesign.arabicFontBold
            setTextColor(CrowDesign.accent); gravity = Gravity.CENTER
        })
        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL }
        screens.forEachIndexed { i, label ->
            tabs.addView(Button(this).apply {
                text = label; textSize = 16f
                typeface = CrowDesign.arabicFontBold
                setTextColor(CrowDesign.text)
                background = CrowDesign.ghost()
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener { screen = i; render() }
            })
        }
        root.addView(tabs)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(content) })
        setContentView(root); render()
    }

    private fun key() = "items_" + screen
    private fun load(): List<String> =
        getSharedPreferences("workspace", MODE_PRIVATE)
            .getString(key(), "")!!.split("\n").filter { it.isNotBlank() }
    private fun save(items: List<String>) =
        getSharedPreferences("workspace", MODE_PRIVATE).edit()
            .putString(key(), items.joinToString("\n")).apply()

    private fun label(t: String, size: Float = 16f,
                      color: Int = CrowDesign.dim) =
        TextView(this).apply { text = t; textSize = size
            setTextColor(color); typeface = CrowDesign.arabicFont
            setPadding(0, 14, 0, 6) }

    private fun render(query: String = "") {
        content.removeAllViews()
        content.addView(label(screens[screen], 22f, CrowDesign.gold))
        val title = EditText(this).apply {
            hint = "عنوان العنصر"; setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim); background = CrowDesign.input()
            setPadding(24, 20, 24, 20) }
        val value = EditText(this).apply {
            hint = "قيمة رقمية اختيارية (مبلغ/عدد/وزن…)"
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim); background = CrowDesign.input()
            setPadding(24, 20, 24, 20) }
        content.addView(title); content.addView(value)
        content.addView(Button(this).apply {
            text = "إضافة وحفظ"; textSize = 18f
            typeface = CrowDesign.arabicFontBold
            setTextColor(CrowDesign.text)
            background = CrowDesign.primary(); minHeight = 140
            setOnClickListener {
                val t = title.text.toString().trim()
                if (t.isNotEmpty()) {
                    val v = value.text.toString().trim()
                    save(load() + if (v.isBlank()) t else t + " — " + v)
                    render()
                }
            }
        })
        val search = EditText(this).apply {
            hint = "ابحث…"; setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim); background = CrowDesign.input()
            setPadding(24, 20, 24, 20); setText(query) }
        content.addView(search)
        content.addView(Button(this).apply {
            text = "بحث"; textSize = 17f
            typeface = CrowDesign.arabicFontBold
            setTextColor(CrowDesign.text); background = CrowDesign.ghost()
            setOnClickListener { render(search.text.toString().trim()) }
        })
        val all = load()
        val shown = all.filter { AppLogic.matches(query, it) }
        val total = AppLogic.total(all.mapNotNull {
            Regex("[0-9]+(?:\\.[0-9]+)?").findAll(it)
                .lastOrNull()?.value?.toDoubleOrNull() })
        content.addView(label(
            "العناصر: " + all.size + " • المجموع الرقمي: " + total,
            17f, CrowDesign.success))
        if (shown.isEmpty()) {
            content.addView(label(
                if (all.isEmpty()) "لا عناصر بعد. أضف أول عنصر من الأعلى."
                else "لا نتائج مطابقة لبحثك."))
            return
        }
        shown.forEach { item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                background = CrowDesign.card(); setPadding(20, 16, 20, 16) }
            row.addView(TextView(this).apply {
                text = item; textSize = 17f
                setTextColor(CrowDesign.text)
                typeface = CrowDesign.arabicFont
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
            row.addView(Button(this).apply {
                text = "حذف"; setTextColor(CrowDesign.text)
                background = CrowDesign.ghost()
                setOnClickListener {
                    save(load().filter { it != item }); render(query) }
            })
            content.addView(row)
        }
    }
}
