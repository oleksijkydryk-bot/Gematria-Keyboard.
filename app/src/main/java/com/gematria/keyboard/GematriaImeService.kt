
package com.gematria.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class GematriaImeService : InputMethodService() {

    private var englishMode = false
    private var pending = ""

    private val runeMap = linkedMapOf(
        "F" to "ᚠ", "U" to "ᚢ", "TH" to "ᚦ",
        "O" to "ᚩ", "R" to "ᚱ", "C" to "ᚳ",
        "G" to "ᚷ", "W" to "ᚹ", "H" to "ᚻ",
        "N" to "ᚾ", "I" to "ᛁ", "J" to "ᛄ",
        "EO" to "ᛇ", "P" to "ᛈ", "X" to "ᛉ",
        "S" to "ᛋ", "T" to "ᛏ", "B" to "ᛒ",
        "E" to "ᛖ", "M" to "ᛗ", "L" to "ᛚ",
        "NG" to "ᛝ", "OE" to "ᛟ", "D" to "ᛞ",
        "A" to "ᚪ", "AE" to "ᚫ", "Y" to "ᚣ",
        "IA" to "ᛡ", "IO" to "ᛡ", "EA" to "ᛠ"
    )

    private val rows = listOf(
        listOf("F", "U", "TH", "O", "R", "C"),
        listOf("G", "W", "H", "N", "I", "J"),
        listOf("EO", "P", "X", "S", "T", "B"),
        listOf("E", "M", "L", "NG", "OE", "D"),
        listOf("A", "AE", "Y", "IA", "IO", "EA")
    )

    override fun onCreateInputView(): View = buildKeyboard()

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(3, 3, 3, 3)
            setBackgroundColor(Color.rgb(25, 26, 31))
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        top.addView(
            makeButton(
                if (englishMode) "EN → RUNES" else "RUNIC KEYS",
                14, 40
            ) {
                flushPending()
                englishMode = !englishMode
                setInputView(buildKeyboard())
            },
            LinearLayout.LayoutParams(0, dp(40), 4f)
        )

        top.addView(
            makeButton("🌐", 22, 40) {
                flushPending()
                val switched = switchToNextInputMethod(false)
                if (!switched) {
                    Toast.makeText(
                        this,
                        "No other keyboard available",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            LinearLayout.LayoutParams(0, dp(40), 1f)
        )

        root.addView(top)

        for (row in rows) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            for (key in row) {
                val text = if (englishMode) key else runeMap[key] ?: key

                line.addView(
                    makeButton(text, 23, 40) {
                        if (englishMode) {
                            typeEnglish(key)
                        } else {
                            currentInputConnection?.commitText(
                                runeMap[key] ?: key, 1
                            )
                        }
                    },
                    LinearLayout.LayoutParams(0, dp(40), 1f)
                )
            }

            root.addView(line)
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        controls.addView(
            makeButton("•", 22, 44) {
                flushPending()
                currentInputConnection?.commitText("•", 1)
            },
            LinearLayout.LayoutParams(0, dp(44), 1f)
        )

        controls.addView(
            makeButton("SPACE", 13, 44) {
                flushPending()
                currentInputConnection?.commitText(" ", 1)
            },
            LinearLayout.LayoutParams(0, dp(44), 2f)
        )

        controls.addView(
            makeButton("⊹", 22, 44) {
                flushPending()
                currentInputConnection?.commitText("⊹", 1)
            },
            LinearLayout.LayoutParams(0, dp(44), 1f)
        )

        controls.addView(
            makeButton("⌫", 22, 44) {
                if (pending.isNotEmpty()) {
                    pending = pending.dropLast(1)
                } else {
                    currentInputConnection?.deleteSurroundingText(1, 0)
                }
            },
            LinearLayout.LayoutParams(0, dp(44), 1f)
        )

        root.addView(controls)

        return root
    }

    private fun makeButton(
        text: String,
        textSize: Int,
        height: Int,
        action: () -> Unit
    ): TextView {
        val button = TextView(this).apply {
            this.text = text
            this.textSize = textSize.toFloat()
            typeface = Typeface.DEFAULT
            gravity = Gravity.CENTER
            includeFontPadding = false
            setTextColor(Color.WHITE)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }

            background = GradientDrawable().apply {
                setColor(Color.rgb(55, 58, 68))
                cornerRadius = dp(8).toFloat()
                setStroke(dp(1), Color.rgb(85, 88, 100))
            }
        }

        val params = LinearLayout.LayoutParams(
            0, dp(height), 1f
        )
        params.setMargins(dp(2), dp(2), dp(2), dp(2))
        button.layoutParams = params

        return button
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun typeEnglish(key: String) {
        pending += key

        val matches = runeMap.keys.filter { it.startsWith(pending) }

        if (matches.isNotEmpty()) {
            val exact = runeMap[pending]
            val longer = matches.any { it.length > pending.length }

            if (exact != null && !longer) {
                currentInputConnection?.commitText(exact, 1)
                pending = ""
            }
        } else {
            val old = pending.dropLast(key.length)
            pending = old

            flushPending()

            pending = key
            val exact = runeMap[pending]
            val longer = runeMap.keys.any {
                it.startsWith(pending) && it.length > pending.length
            }

            if (exact != null && !longer) {
                currentInputConnection?.commitText(exact, 1)
                pending = ""
            }
        }
    }

    private fun flushPending() {
        if (pending.isNotEmpty()) {
            val rune = runeMap[pending]
            if (rune != null) {
                currentInputConnection?.commitText(rune, 1)
            } else {
                currentInputConnection?.commitText(pending, 1)
            }
            pending = ""
        }
    }
}
