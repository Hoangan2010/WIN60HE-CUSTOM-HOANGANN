package com.hoangan.win60he

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.content.res.ColorStateList
import android.view.Gravity
import android.widget.*
import android.app.AlertDialog

class MainActivity : Activity() {

    private val keyColors = mutableMapOf<String, Int>()
    private val keyButtons = mutableMapOf<String, Button>()

    private val rows = listOf(
        listOf("ESC", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "BACK"),
        listOf("TAB", "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]"),
        listOf("CAPS", "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'", "ENTER"),
        listOf("SHIFT", "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/", "SHIFT"),
        listOf("CTRL", "WIN", "ALT", "SPACE", "ALT", "FN", "CTRL")
    )

    private val colors = intArrayOf(
        Color.RED,
        Color.GREEN,
        Color.BLUE,
        Color.CYAN,
        Color.MAGENTA,
        Color.YELLOW,
        Color.WHITE,
        Color.rgb(255, 120, 0),
        Color.rgb(150, 0, 255),
        Color.rgb(255, 50, 120)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val main = LinearLayout(this)
        main.orientation = LinearLayout.VERTICAL
        main.setPadding(12, 25, 12, 15)
        main.setBackgroundColor(Color.rgb(15, 15, 15))

        val title = TextView(this)
        title.text = "WIN60HE CUSTOM"
        title.textSize = 25f
        title.gravity = Gravity.CENTER
        title.setTextColor(Color.RED)
        title.typeface = Typeface.DEFAULT_BOLD

        val subtitle = TextView(this)
        subtitle.text = "CHỈNH LED RIÊNG TỪNG PHÍM"
        subtitle.textSize = 14f
        subtitle.gravity = Gravity.CENTER
        subtitle.setTextColor(Color.WHITE)

        val selected = TextView(this)
        selected.text = "Chưa chọn phím"
        selected.textSize = 17f
        selected.gravity = Gravity.CENTER
        selected.setTextColor(Color.YELLOW)

        main.addView(title)
        main.addView(subtitle)
        main.addView(selected)

        val scroll = ScrollView(this)
        val keyboard = LinearLayout(this)
        keyboard.orientation = LinearLayout.VERTICAL
        keyboard.setPadding(0, 25, 0, 20)

        for (row in rows) {
            val line = LinearLayout(this)
            line.orientation = LinearLayout.HORIZONTAL
            line.gravity = Gravity.CENTER

            for (key in row) {
                val button = Button(this)
                button.text = key
                button.textSize = 9f
                button.setTextColor(Color.WHITE)
                button.setPadding(0, 0, 0, 0)

                val color = keyColors[key] ?: Color.DKGRAY
                button.backgroundTintList =
                    ColorStateList.valueOf(color)

                val weight = when (key) {
                    "SPACE" -> 3f
                    "BACK", "ENTER", "SHIFT", "CAPS", "CTRL" -> 1.5f
                    else -> 1f
                }

                val params = LinearLayout.LayoutParams(
                    0, 58, weight
                )
                params.setMargins(2, 3, 2, 3)

                line.addView(button, params)

                button.setOnClickListener {
                    selected.text = "Đang chọn: $key"
                    showColorPicker(key)
                }

                keyButtons[key] = button
            }

            keyboard.addView(line)
        }

        scroll.addView(keyboard)
        main.addView(scroll)

        val reset = Button(this)
        reset.text = "RESET MÀU"
        reset.setOnClickListener {
            keyColors.clear()
            keyButtons.forEach { (key, button) ->
                button.backgroundTintList =
                    ColorStateList.valueOf(Color.DKGRAY)
            }
            selected.text = "Đã reset màu"
        }

        main.addView(reset)

        setContentView(main)
    }

    private fun showColorPicker(key: String) {
        val names = arrayOf(
            "Đỏ", "Xanh lá", "Xanh dương",
            "Cyan", "Tím hồng", "Vàng",
            "Trắng", "Cam", "Tím", "Hồng"
        )

        AlertDialog.Builder(this)
            .setTitle("Chọn màu cho phím $key")
            .setItems(names) { _, which ->
                val color = colors[which]

                keyColors[key] = color

                keyButtons[key]?.backgroundTintList =
                    ColorStateList.valueOf(color)

                Toast.makeText(
                    this,
                    "Đã đổi màu phím $key",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
