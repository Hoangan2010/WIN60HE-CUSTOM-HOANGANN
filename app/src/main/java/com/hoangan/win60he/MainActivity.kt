package com.hoangan.win60he

import android.app.Activity
import android.app.PendingIntent
import android.content.*
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.graphics.Typeface

class MainActivity : Activity() {

    private lateinit var usbManager: UsbManager
    private lateinit var status: TextView

    private val permissionAction = "com.hoangan.win60he.USB_PERMISSION"

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {

                permissionAction -> {
                    val device = intent.getParcelableExtra<UsbDevice>(
                        UsbManager.EXTRA_DEVICE
                    )

                    if (intent.getBooleanExtra(
                            UsbManager.EXTRA_PERMISSION_GRANTED, false
                        ) && device != null) {
                        showConnected(device)
                    } else {
                        status.text = "● CHƯA ĐƯỢC CẤP QUYỀN USB"
                        status.setTextColor(Color.RED)
                    }
                }

                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    checkUsb()
                }

                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    status.text = "● USB ĐÃ NGẮT KẾT NỐI"
                    status.setTextColor(Color.RED)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        usbManager = getSystemService(USB_SERVICE) as UsbManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(25, 25, 25, 25)
            setBackgroundColor(Color.rgb(12, 14, 20))
        }

        val title = TextView(this).apply {
            text = "WIN60HE CUSTOM"
            textSize = 26f
            setTextColor(Color.rgb(255, 55, 75))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "● ĐANG KIỂM TRA USB..."
            textSize = 15f
            setTextColor(Color.YELLOW)
            gravity = Gravity.CENTER
            setPadding(0, 35, 0, 35)
        }

        val button = Button(this).apply {
            text = "KIỂM TRA USB"
            setOnClickListener { checkUsb() }
        }

        root.addView(title)
        root.addView(status)
        root.addView(button)

        setContentView(root)

        val filter = IntentFilter().apply {
            addAction(permissionAction)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }

        registerReceiver(usbReceiver, filter, RECEIVER_NOT_EXPORTED)

        checkUsb()
    }

    private fun checkUsb() {
        val devices = usbManager.deviceList

        if (devices.isEmpty()) {
            status.text = "● CHƯA PHÁT HIỆN USB"
            status.setTextColor(Color.YELLOW)
            return
        }

        val device = devices.values.first()

        status.text = "● ĐÃ PHÁT HIỆN USB\nĐANG XIN QUYỀN..."
        status.setTextColor(Color.GREEN)

        if (usbManager.hasPermission(device)) {
            showConnected(device)
        } else {
            val intent = PendingIntent.getBroadcast(
                this,
                0,
                Intent(permissionAction).setPackage(packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            usbManager.requestPermission(device, intent)
        }
    }

    private fun showConnected(device: UsbDevice) {
        status.text = """
            ● USB CONNECTED
            
            Thiết bị: ${device.productName ?: "Unknown"}
            Nhà sản xuất: ${device.manufacturerName ?: "Unknown"}
            Vendor ID: ${device.vendorId}
            Product ID: ${device.productId}
            
            ĐÃ CẤP QUYỀN TRUY CẬP USB
        """.trimIndent()

        status.setTextColor(Color.GREEN)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(usbReceiver)
    }
}
