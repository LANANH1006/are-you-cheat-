package com.ffvn.gamingvpn

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var configInfo: TextView

    private val pickConfig = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 30, 24, 30)
            setBackgroundColor(Color.rgb(11, 16, 24))
        }

        fun label(text: String, size: Float, color: Int): TextView {
            return TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(color)
                gravity = Gravity.CENTER
                setPadding(8, 12, 8, 12)
            }
        }

        val green = Color.rgb(53, 255, 174)
        val white = Color.WHITE

        root.addView(label("FFVN GAMING VPN", 27f, green))
        root.addView(label("ANDROID VPN CLIENT", 13f, white))

        status = label("● CHƯA KẾT NỐI", 18f, Color.YELLOW)
        root.addView(status)

        val choose = Button(this).apply {
            text = "CHỌN CẤU HÌNH WIREGUARD"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    type = "*/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
                startActivityForResult(intent, pickConfig)
            }
        }
        root.addView(choose)

        configInfo = label("Chưa có cấu hình VPN", 14f, white)
        root.addView(configInfo)

        val connect = Button(this).apply {
            text = "CONNECT"
            isEnabled = false
        }
        root.addView(connect)

        root.addView(label(
            "Chưa có máy chủ VPN. Ứng dụng chưa tạo kết nối Internet qua VPN.",
            13f,
            Color.LTGRAY
        ))

        setContentView(root)
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == pickConfig && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            if (uri != null) {
                val name = uri.lastPathSegment ?: "Đã chọn tệp"
                configInfo.text = "Đã chọn: $name"
                status.text = "● ĐÃ CHỌN FILE"
            }
        }
    }
}
