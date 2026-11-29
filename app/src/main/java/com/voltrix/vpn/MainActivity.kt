
package com.voltrix.vpn

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private var connected = false
    private lateinit var status: TextView
    private lateinit var connectButton: TextView

    private val blue = Color.rgb(35, 155, 255)
    private val background = Color.rgb(8, 12, 22)
    private val muted = Color.rgb(145, 160, 185)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 35, 24, 24)
            setBackgroundColor(background)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                gravity = Gravity.CENTER
                if (bold) setTypeface(null, Typeface.BOLD)
            }
        }

        val logo = text("VOLTRIX", 30f, Color.WHITE, true)
        content.addView(logo)

        val subtitle = text("SECURE CONNECTION", 11f, blue, true)
        subtitle.letterSpacing = 0.22f
        content.addView(subtitle)

        val space = View(this)
        content.addView(space, LinearLayout.LayoutParams(1, 55))

        status = text("NOT CONNECTED", 14f, muted, true)
        content.addView(status)

        connectButton = text("⏻", 76f, Color.WHITE, true).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(17, 91, 165))
                setStroke(3, blue)
            }
            elevation = 14f
            gravity = Gravity.CENTER
        }

        val buttonParams = LinearLayout.LayoutParams(190, 190)
        buttonParams.setMargins(0, 25, 0, 25)
        content.addView(connectButton, buttonParams)

        connectButton.setOnClickListener {
            Toast.makeText(
                this,
                "VPN engine is not configured yet",
                Toast.LENGTH_SHORT
            ).show()
        }

        content.addView(
            text("Tap to connect", 16f, Color.WHITE, true)
        )

        val spacer = View(this)
        content.addView(spacer, LinearLayout.LayoutParams(1, 45))

        content.addView(text("SELECT LOCATION", 12f, muted, true))

        val country = TextView(this).apply {
            text = "🇩🇪   Germany                     ›"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(20, 20, 20, 20)
            background = GradientDrawable().apply {
                setColor(Color.rgb(19, 28, 44))
                cornerRadius = 20f
                setStroke(1, Color.rgb(40, 65, 95))
            }
        }

        val countryParams = LinearLayout.LayoutParams(
            -1, -2
        )
        countryParams.setMargins(0, 15, 0, 25)
        content.addView(country, countryParams)

        country.setOnClickListener {
            val countries = arrayOf(
                "Germany",
                "Netherlands",
                "France",
                "Poland"
            )

            AlertDialog.Builder(this)
                .setTitle("Select server")
                .setItems(countries) { _, which ->
                    country.text = "🌐   ${countries[which]}                     ›"
                }
                .show()
        }

        content.addView(
            text("YOUR CONNECTION", 12f, muted, true)
        )

        val info = text(
            "Protocol: WireGuard\nStatus: Waiting for setup\nEncryption: Not connected",
            14f,
            Color.WHITE
        )
        info.setPadding(10, 20, 10, 20)
        content.addView(info)

        content.addView(
            text("VOLTRIX VPN  •  VERSION 1.0", 10f, muted)
        )

        scroll.addView(content)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(root)
    }
}
