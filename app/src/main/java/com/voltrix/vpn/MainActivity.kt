
package com.voltrix.vpn

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*
import android.text.TextWatcher
import android.text.Editable
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config

class MainActivity : Activity() {

    private lateinit var countryButton: TextView
    private lateinit var status: TextView
    private lateinit var connectButton: TextView

    private val blue = Color.rgb(35, 155, 255)
    private val bg = Color.rgb(8, 12, 22)
    private val muted = Color.rgb(145, 160, 185)

    private val backend by lazy { GoBackend(this) }
    private val tunnel = VoltrixTunnel()

    private var vpnConfig: Config? = null
    private var connected = false

    private val CONFIG_REQUEST = 1001
    private val VPN_REQUEST = 1002

    private val countries = listOf(
        "🇩🇪 Germany",
        "🇳🇱 Netherlands",
        "🇫🇷 France",
        "🇵🇱 Poland",
        "🇬🇧 United Kingdom",
        "🇨🇭 Switzerland",
        "🇸🇪 Sweden",
        "🇳🇴 Norway",
        "🇫🇮 Finland",
        "🇮🇹 Italy",
        "🇪🇸 Spain",
        "🇹🇷 Turkey",
        "🇺🇸 United States",
        "🇨🇦 Canada",
        "🇧🇷 Brazil",
        "🇲🇽 Mexico",
        "🇦🇷 Argentina",
        "🇯🇵 Japan",
        "🇸🇬 Singapore",
        "🇰🇷 South Korea",
        "🇮🇳 India",
        "🇭🇰 Hong Kong",
        "🇦🇺 Australia",
        "🇳🇿 New Zealand",
        "🇿🇦 South Africa"
    )

    private var selectedCountry = "🇩🇪 Germany"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("voltrix", MODE_PRIVATE)
        selectedCountry = prefs.getString(
            "country", "🇩🇪 Germany"
        ) ?: "🇩🇪 Germany"

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 35, 24, 24)
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        fun makeText(
            value: String,
            size: Float,
            color: Int,
            bold: Boolean = false
        ): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                gravity = Gravity.CENTER
                if (bold) setTypeface(null, Typeface.BOLD)
            }
        }

        content.addView(
            makeText("VOLTRIX", 32f, Color.WHITE, true)
        )

        content.addView(
            makeText("SECURE CONNECTION", 11f, blue, true)
        )

        status = makeText(
            "NOT CONNECTED", 14f, muted, true
        )
        content.addView(status)

        connectButton = makeText(
            "⏻", 76f, Color.WHITE, true
        ).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(17, 91, 165))
                setStroke(3, blue)
            }
        }

        content.addView(
            connectButton,
            LinearLayout.LayoutParams(190, 190).apply {
                setMargins(0, 25, 0, 25)
            }
        )

        connectButton.setOnClickListener {
            if (connected) {
                disconnectVpn()
            } else if (vpnConfig == null) {
                chooseConfig()
            } else {
                requestVpnPermission()
            }
        }

        content.addView(
            makeText("Tap to connect", 16f, Color.WHITE, true)
        )

        content.addView(
            makeText("SELECT LOCATION", 12f, muted, true)
        )

        countryButton = TextView(this).apply {
            text = "$selectedCountry     ›"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(20, 20, 20, 20)
            background = GradientDrawable().apply {
                setColor(Color.rgb(19, 28, 44))
                cornerRadius = 20f
                setStroke(1, Color.rgb(40, 65, 95))
            }
        }

        content.addView(
            countryButton,
            LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(0, 15, 0, 25)
            }
        )

        countryButton.setOnClickListener {
            showCountryPicker()
        }

        content.addView(
            makeText("YOUR CONNECTION", 12f, muted, true)
        )

        val info = makeText(
            "Protocol: WireGuard\n" +
            "Status: Waiting for setup\n" +
            "Encryption: Not connected",
            14f,
            Color.WHITE
        )

        info.setPadding(10, 20, 10, 20)
        content.addView(info)

        content.addView(
            makeText("25 GLOBAL LOCATIONS", 11f, blue, true)
        )

        content.addView(
            makeText("VOLTRIX VPN • VERSION 1.0", 10f, muted)
        )

        scroll.addView(content)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, -1)
        )

        setContentView(root)
    }

    private fun chooseConfig() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }

        startActivityForResult(intent, CONFIG_REQUEST)
    }

    private fun requestVpnPermission() {
        val intent = VpnService.prepare(this)

        if (intent != null) {
            startActivityForResult(intent, VPN_REQUEST)
        } else {
            connectVpn()
        }
    }

    @Deprecated("Legacy activity result API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == CONFIG_REQUEST &&
            resultCode == Activity.RESULT_OK
        ) {
            val uri = data?.data ?: return

            try {
                contentResolver.openInputStream(uri).use { stream ->
                    if (stream == null) {
                        throw Exception("Cannot read config")
                    }
                    vpnConfig = Config.parse(stream)
                }

                Toast.makeText(
                    this,
                    "WireGuard config loaded",
                    Toast.LENGTH_SHORT
                ).show()

                requestVpnPermission()

            } catch (e: Exception) {
                vpnConfig = null
                showError("Invalid WireGuard config: ${e.message}")
            }
        }

        if (requestCode == VPN_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                connectVpn()
            } else {
                showError("VPN permission was not granted")
            }
        }
    }

    private fun connectVpn() {
        val config = vpnConfig ?: run {
            chooseConfig()
            return
        }

        status.text = "CONNECTING..."

        Thread {
            try {
                backend.setState(
                    tunnel,
                    Tunnel.State.UP,
                    config
                )

                runOnUiThread {
                    connected = true
                    status.text = "CONNECTED"
                    connectButton.text = "×"
                    Toast.makeText(
                        this,
                        "WireGuard tunnel started",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    connected = false
                    status.text = "CONNECTION ERROR"
                    connectButton.text = "⏻"
                    showError(e.message ?: "Unknown error")
                }
            }
        }.start()
    }

    private fun disconnectVpn() {
        status.text = "DISCONNECTING..."

        Thread {
            try {
                backend.setState(
                    tunnel,
                    Tunnel.State.DOWN,
                    null
                )

                runOnUiThread {
                    connected = false
                    status.text = "NOT CONNECTED"
                    connectButton.text = "⏻"
                }

            } catch (e: Exception) {
                runOnUiThread {
                    showError(e.message ?: "Disconnect error")
                }
            }
        }.start()
    }

    private fun showError(message: String) {
        AlertDialog.Builder(this)
            .setTitle("VOLTRIX VPN")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showCountryPicker() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 10, 20, 10)
        }

        val search = EditText(this).apply {
            hint = "Search country..."
            textSize = 16f
            maxLines = 1
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
        }

        val list = ListView(this)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            countries.toMutableList()
        )

        list.adapter = adapter

        layout.addView(
            search,
            LinearLayout.LayoutParams(-1, -2)
        )

        layout.addView(
            list,
            LinearLayout.LayoutParams(-1, 420)
        )

        val dialog = AlertDialog.Builder(this)
            .setTitle("Choose your region")
            .setView(layout)
            .setNegativeButton("Close", null)
            .create()

        search.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    adapter.filter.filter(s)
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )

        list.setOnItemClickListener { _, _, position, _ ->
            selectedCountry =
                adapter.getItem(position) ?: countries[0]

            countryButton.text = "$selectedCountry     ›"

            getSharedPreferences(
                "voltrix", MODE_PRIVATE
            ).edit().putString(
                "country", selectedCountry
            ).apply()

            dialog.dismiss()
        }

        dialog.show()
    }
}
