package com.hoangan.win60he

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.hardware.usb.UsbManager
import android.content.Context

class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(35, 50, 35, 35)

        layout.setBackgroundColor(0xFF101010.toInt())

        val title = TextView(this)
        title.text = "WIN60HE CUSTOM"
        title.textSize = 27f
        title.setTextColor(0xFFFF3333.toInt())

        status = TextView(this)
        status.text = "Trạng thái: Chưa kết nối"
        status.textSize = 17f
        status.setTextColor(0xFFFFFFFF.toInt())

        val connect = Button(this)
        connect.text = "KẾT NỐI BÀN PHÍM"

        connect.setOnClickListener {
            checkKeyboard()
        }

        val red = Button(this)
        red.text = "LED ĐỎ"

        red.setOnClickListener {
            Toast.makeText(this, "Chức năng LED đang phát triển", Toast.LENGTH_SHORT).show()
        }

        val blue = Button(this)
        blue.text = "LED XANH"

        blue.setOnClickListener {
            Toast.makeText(this, "Chức năng LED đang phát triển", Toast.LENGTH_SHORT).show()
        }

        val rainbow = Button(this)
        rainbow.text = "LED RGB"

        rainbow.setOnClickListener {
            Toast.makeText(this, "Chức năng LED đang phát triển", Toast.LENGTH_SHORT).show()
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(connect)
        layout.addView(red)
        layout.addView(blue)
        layout.addView(rainbow)

        setContentView(layout)
    }

    private fun checkKeyboard() {
        val manager = getSystemService(Context.USB_SERVICE) as UsbManager
        val devices = manager.deviceList

        if (devices.isNotEmpty()) {
            status.text = "Đã phát hiện thiết bị USB!"
        } else {
            status.text = "Chưa phát hiện bàn phím!"
        }
    }
}
