
package com.voltrix.vpn

import android.app.Activity
import android.app.AlertDialog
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
    private val backgroundColor = Color.rgb(8, 12, 22)
    private val muted = Color.rgb(145, 160, 185)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 35, 24, 24)
            setBackgroundColor(backgroundColor)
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
            makeText("VOLTRIX", 30f, Color.WHITE, true)
        )

        content.addView(
            makeText("SECURE CONNECTION", 11f, blue, true)
        )

        content.addView(
            makeText("NOT CONNECTED", 14f, muted, true).also {
                status = it
            }
        )

        connectButton = makeText(
            "⏻", 76f, Color.WHITE, true
        ).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(17, 91, 165))
                setStroke(3, blue)
            }
        }

        val buttonParams = LinearLayout.LayoutParams(190, 190)
        buttonParams.setMargins(0, 25, 0, 25)
        content.addView(connectButton, buttonParams)

        connectButton.setOnClickListener {
            Toast.makeText(
                this,
                "WireGuard engine is not configured yet",
                Toast.LENGTH_SHORT
            ).show()
        }

        content.addView(
            makeText("Tap to connect", 16f, Color.WHITE, true)
        )

        content.addView(
            makeText("SELECT LOCATION", 12f, muted, true)
        )

        val country = TextView(this).apply {
            text = "🇩🇪   Germany                     ›"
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
            country,
            LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(0, 15, 0, 25)
            }
        )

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
                    country.text =
                        "🌐   ${countries[which]}   ›"
                }
                .show()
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
            makeText(
                "VOLTRIX VPN • VERSION 1.0",
                10f,
                muted
            )
        )

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, -1)
        )

        setContentView(root)
    }
}
