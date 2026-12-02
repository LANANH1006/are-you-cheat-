package com.ffvn.gamingvpn

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.net.VpnService
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var configInfo: TextView
    private var selectedConfig: Config? = null
    private var backend: GoBackend? = null

    private val executor = Executors.newSingleThreadExecutor()
    private val pickConfig = 1001
    private val vpnPermission = 1002

    private val tunnel = object : Tunnel {
        override fun getName(): String = "FFVN"

        override fun onStateChange(newState: Tunnel.State) {
            runOnUiThread {
                status.text = when (newState) {
                    Tunnel.State.UP -> "● ĐÃ KẾT NỐI"
                    Tunnel.State.DOWN -> "● ĐÃ NGẮT KẾT NỐI"
                    else -> "● ĐANG KẾT NỐI..."
                }
            }
        }
    }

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

        root.addView(label("FFVN GAMING VPN", 27f, green))
        root.addView(label("WIREGUARD VPN CLIENT", 13f, Color.WHITE))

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

        configInfo = label("Chưa có cấu hình VPN", 14f, Color.WHITE)
        root.addView(configInfo)

        val connect = Button(this).apply {
            text = "CONNECT"
            setOnClickListener {
                if (selectedConfig == null) {
                    Toast.makeText(
                        this@MainActivity,
                        "Hãy chọn file .conf trước",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    requestVpnPermission()
                }
            }
        }
        root.addView(connect)

        val disconnect = Button(this).apply {
            text = "DISCONNECT"
            setOnClickListener {
                disconnectTunnel()
            }
        }
        root.addView(disconnect)

        root.addView(
            label(
                "Sử dụng cấu hình WireGuard hợp lệ. VPN không đảm bảo giảm ping.",
                13f,
                Color.LTGRAY
            )
        )

        setContentView(root)
    }

    private fun requestVpnPermission() {
        val intent = VpnService.prepare(this)
        if (intent != null) {
            startActivityForResult(intent, vpnPermission)
        } else {
            connectTunnel()
        }
    }

    private fun connectTunnel() {
        val config = selectedConfig ?: return

        status.text = "● ĐANG KẾT NỐI..."

        executor.execute {
            try {
                if (backend == null) {
                    backend = GoBackend(applicationContext)
                }

                backend!!.setState(tunnel, Tunnel.State.UP, config)

                runOnUiThread {
                    status.text = "● ĐÃ KẾT NỐI"
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "● KẾT NỐI THẤT BẠI"
                    Toast.makeText(
                        this,
                        e.message ?: "Không thể kết nối VPN",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun disconnectTunnel() {
        val currentBackend = backend

        if (currentBackend == null) {
            status.text = "● CHƯA KẾT NỐI"
            return
        }

        status.text = "● ĐANG NGẮT..."

        executor.execute {
            try {
                currentBackend.setState(tunnel, Tunnel.State.DOWN, null)

                runOnUiThread {
                    status.text = "● ĐÃ NGẮT KẾT NỐI"
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "● NGẮT KẾT NỐI THẤT BẠI"
                    Toast.makeText(
                        this,
                        e.message ?: "Không thể ngắt VPN",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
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
                try {
                    val input = contentResolver.openInputStream(uri)
                        ?: throw Exception("Không đọc được file")

                    input.use {
                        selectedConfig = Config.parse(it)
                    }

                    configInfo.text = "Đã nạp cấu hình WireGuard"
                    status.text = "● SẴN SÀNG"
                } catch (e: Exception) {
                    selectedConfig = null
                    configInfo.text = "Không đọc được cấu hình"
                    Toast.makeText(
                        this,
                        e.message ?: "File cấu hình không hợp lệ",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        if (requestCode == vpnPermission) {
            if (resultCode == RESULT_OK) {
                connectTunnel()
            } else {
                status.text = "● CHƯA ĐƯỢC CẤP QUYỀN VPN"
            }
        }
    }
}
