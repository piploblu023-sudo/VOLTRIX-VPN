
package com.voltrix.vpn

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*
import android.text.TextWatcher
import android.text.Editable

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var connectButton: TextView
    private lateinit var countryButton: TextView
    private lateinit var info: TextView

    private val blue = Color.rgb(35, 155, 255)
    private val bg = Color.rgb(8, 12, 22)
    private val muted = Color.rgb(145, 160, 185)

    private var connected = false
    private var selectedCountry = "🇩🇪 Germany"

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        selectedCountry = getSharedPreferences(
            "voltrix", MODE_PRIVATE
        ).getString("country", "🇩🇪 Germany") ?: "🇩🇪 Germany"

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 30, 24, 24)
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
            makeText("VOLTRIX", 34f, Color.WHITE, true)
        )

        content.addView(
            makeText("SECURE CONNECTION", 12f, blue, true)
        )

        val space = LinearLayout.LayoutParams(
            -1, 25
        )
        content.addView(Space(this), space)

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
                setMargins(0, 25, 0, 20)
            }
        )

        connectButton.setOnClickListener {
            if (connected) {
                connected = false
                status.text = "NOT CONNECTED"
                connectButton.text = "⏻"
                info.text = "Protocol: WireGuard\nStatus: Server not configured"
            } else {
                AlertDialog.Builder(this)
                    .setTitle("VOLTRIX VPN")
                    .setMessage(
                        "Сервер пока не настроен.\n\n" +
                        "Сначала необходимо подключить сервер VOLTRIX VPN."
                    )
                    .setPositiveButton("Понятно", null)
                    .show()
            }
        }

        content.addView(
            makeText("Tap to connect", 15f, Color.WHITE, true)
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

        info = makeText(
            "Protocol: WireGuard\n" +
            "Status: Server not configured\n" +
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
                    s: CharSequence?, start: Int,
                    count: Int, after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?, start: Int,
                    before: Int, count: Int
                ) {
                    adapter.filter.filter(s)
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            }
        )

        list.setOnItemClickListener { _, _, position, _ ->

            selectedCountry =
                adapter.getItem(position) ?: countries[0]

            countryButton.text = "$selectedCountry     ›"

            getSharedPreferences(
                "voltrix", MODE_PRIVATE
            ).edit()
                .putString("country", selectedCountry)
                .apply()

            dialog.dismiss()
        }

        dialog.show()
    }
}
