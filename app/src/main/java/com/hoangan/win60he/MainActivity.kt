package com.hoangan.win60he

import android.app.Activity
import android.app.PendingIntent
import android.content.*
import android.hardware.usb.*
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var usbManager: UsbManager
    private lateinit var status: TextView

    private var connection: UsbDeviceConnection? = null
    private var usbInterface: UsbInterface? = null
    private var outEndpoint: UsbEndpoint? = null

    private val permissionAction = "com.hoangan.win60he.USB_PERMISSION"

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == permissionAction) {
                val device = intent.getParcelableExtra<UsbDevice>(
                    UsbManager.EXTRA_DEVICE
                )

                if (intent.getBooleanExtra(
                        UsbManager.EXTRA_PERMISSION_GRANTED, false
                    ) && device != null) {
                    connectKeyboard(device)
                } else {
                    status.text = "USB CHƯA ĐƯỢC CẤP QUYỀN"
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
            setPadding(20, 25, 20, 20)
            setBackgroundColor(Color.rgb(12, 14, 20))
        }

        val title = TextView(this).apply {
            text = "WIN60HE CUSTOM"
            textSize = 25f
            setTextColor(Color.rgb(255, 55, 75))
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "ĐANG KIỂM TRA USB..."
            textSize = 14f
            setTextColor(Color.YELLOW)
            gravity = Gravity.CENTER
            setPadding(0, 25, 0, 25)
        }

        root.addView(title)
        root.addView(status)

        addColorButton(root, "🔴 ĐỎ", 255, 0, 0)
        addColorButton(root, "🟢 XANH LÁ", 0, 255, 0)
        addColorButton(root, "🔵 XANH DƯƠNG", 0, 0, 255)
        addColorButton(root, "🟣 TÍM", 160, 0, 255)
        addColorButton(root, "⚪ TRẮNG", 255, 255, 255)

        setContentView(root)

        registerReceiver(
            receiver,
            IntentFilter(permissionAction),
            RECEIVER_NOT_EXPORTED
        )

        checkUSB()
    }

    private fun addColorButton(
        root: LinearLayout,
        name: String,
        r: Int,
        g: Int,
        b: Int
    ) {
        val button = Button(this)
        button.text = name

        button.setOnClickListener {
            if (connection == null) {
                Toast.makeText(this, "Chưa kết nối USB!", Toast.LENGTH_SHORT).show()
            } else {
                sendColor(r, g, b)
            }
        }

        root.addView(
            button,
            LinearLayout.LayoutParams(-1, 55).apply {
                setMargins(0, 5, 0, 5)
            }
        )
    }

    private fun checkUSB() {
        val devices = usbManager.deviceList

        if (devices.isEmpty()) {
            status.text = "USB CHƯA KẾT NỐI"
            return
        }

        val device = devices.values.first()

        if (usbManager.hasPermission(device)) {
            connectKeyboard(device)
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

    private fun connectKeyboard(device: UsbDevice) {
        connection?.close()
        connection = null

        for (i in 0 until device.interfaceCount) {
            val intf = device.getInterface(i)

            if (intf.interfaceClass != UsbConstants.USB_CLASS_HID) continue

            for (j in 0 until intf.endpointCount) {
                val endpoint = intf.getEndpoint(j)

                if (endpoint.direction == UsbConstants.USB_DIR_OUT) {
                    if (usbManager.openDevice(device)?.let {
                            if (it.claimInterface(intf, true)) {
                                connection = it
                                usbInterface = intf
                                outEndpoint = endpoint
                                true
                            } else {
                                it.close()
                                false
                            }
                        } == true) {
                        status.text = "USB CONNECTED\nSẴN SÀNG ĐỔI LED"
                        status.setTextColor(Color.GREEN)
                        return
                    }
                }
            }
        }

        status.text = "USB ĐÃ NHẬN\nKHÔNG TÌM THẤY CỔNG GỬI HID"
        status.setTextColor(Color.RED)
    }

    private fun sendColor(r: Int, g: Int, b: Int) {
        val conn = connection ?: return
        val endpoint = outEndpoint ?: return

        val data = ByteArray(64)

        // HID Report ID
        data[0] = 1

        // AULA WIN60HE lighting command
        data[1] = 0x07
        data[2] = 0x00
        data[3] = 0x00
        data[4] = 0x00
        data[5] = 0x0E

        // Static lighting mode
        data[6] = 0x00

        // Speed
        data[7] = 0x03

        // Brightness
        data[8] = 0x03

        // RGB
        data[9] = r.toByte()
        data[10] = g.toByte()
        data[11] = b.toByte()

        val result = conn.bulkTransfer(
            endpoint,
            data,
            data.size,
            1000
        )

        if (result >= 0) {
            status.text = "ĐÃ GỬI LỆNH LED\nRGB: $r, $g, $b"
            status.setTextColor(Color.GREEN)
        } else {
            status.text = "GỬI LỆNH THẤT BẠI ($result)"
            status.setTextColor(Color.RED)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        connection?.close()
        unregisterReceiver(receiver)
    }
}
