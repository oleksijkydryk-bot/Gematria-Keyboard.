
package com.gematria.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.Paint
import android.graphics.Canvas
import android.graphics.RectF
import android.graphics.Path
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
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

    override fun onCreateInputView(): View {
        return buildKeyboard()
    }

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(3), dp(2), dp(3), dp(53))
            setBackgroundColor(Color.BLACK)
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        top.addView(
            makeButton(
                if (englishMode) "EN → RUNES" else "RUNIC KEYS",
                12
            ) {
                flushPending()
                englishMode = !englishMode
                setInputView(buildKeyboard())
            },
            LinearLayout.LayoutParams(0, dp(34), 4f)
        )

        top.addView(
            KeyboardSwitchView().apply {
                setOnClickListener {
                    flushPending()
                    if (!switchToNextInputMethod(false)) {
                        Toast.makeText(
                            this@GematriaImeService,
                            "No other keyboard available",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            },
            LinearLayout.LayoutParams(0, dp(34), 1f)
        )

        root.addView(top)

        for (row in rows) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            for (key in row) {
                val text = if (englishMode) key else runeMap[key] ?: key

                line.addView(
                    makeButton(text, if (englishMode) 15 else 21) {
                        if (englishMode) {
                            typeEnglish(key)
                        } else {
                            currentInputConnection?.commitText(
                                runeMap[key] ?: key, 1
                            )
                        }
                    },
                    LinearLayout.LayoutParams(0, dp(37), 1f)
                )
            }

            root.addView(line)
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        controls.addView(
            makeButton("•", 18) {
                flushPending()
                currentInputConnection?.commitText("•", 1)
            },
            LinearLayout.LayoutParams(0, dp(37), 1f)
        )

        controls.addView(
            makeButton("SPACE", 11) {
                flushPending()
                currentInputConnection?.commitText(" ", 1)
            },
            LinearLayout.LayoutParams(0, dp(37), 2f)
        )

        controls.addView(
            makeButton("⊹", 18) {
                flushPending()
                currentInputConnection?.commitText("⊹", 1)
            },
            LinearLayout.LayoutParams(0, dp(37), 1f)
        )

        controls.addView(
            makeButton("⌫", 18) {
                if (pending.isNotEmpty()) {
                    pending = pending.dropLast(1)
                } else {
                    currentInputConnection?.deleteSurroundingText(1, 0)
                }
            },
            LinearLayout.LayoutParams(0, dp(37), 1f)
        )

        // Синяя кнопка отправки в правом нижнем углу
        controls.addView(
            SendButtonView().apply {
                setOnClickListener {
                    
private fun sendMessage() {
    flushPending()

    val connection = currentInputConnection ?: return

    val actionId = currentInputEditorInfo
        ?.imeOptions
        ?.and(EditorInfo.IME_MASK_ACTION)
        ?: EditorInfo.IME_ACTION_NONE

    val actionHandled =
        actionId != EditorInfo.IME_ACTION_NONE &&
        actionId != EditorInfo.IME_ACTION_UNSPECIFIED &&
        connection.performEditorAction(actionId)

    if (!actionHandled) {
        connection.sendKeyEvent(
            KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)
        )
        connection.sendKeyEvent(
            KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)
        )
    }
}

                }
            },
            LinearLayout.LayoutParams(0, dp(37), 1f).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
        )

        root.addView(controls)
        return root
    }

    private fun sendMessage() {
        flushPending()

        val connection = currentInputConnection ?: return
        val actionId = currentInputEditorInfo
            ?.imeOptions
            ?.and(EditorInfo.IME_MASK_ACTION)
            ?: EditorInfo.IME_ACTION_NONE

        if (
            actionId != EditorInfo.IME_ACTION_NONE &&
            actionId != EditorInfo.IME_ACTION_UNSPECIFIED
        ) {
            connection.performEditorAction(actionId)
        } else {
            connection.sendKeyEvent(
                KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)
            )
            connection.sendKeyEvent(
                KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)
            )
        }
    }

    // Рисуем синюю клавишу и белую стрелку без эмодзи
    private inner class SendButtonView : View(this@GematriaImeService) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        init {
            contentDescription = "Send message"
            isClickable = true
            isFocusable = true
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val rect = RectF(
                dp(1).toFloat(),
                dp(1).toFloat(),
                (width - dp(1)).toFloat(),
                (height - dp(1)).toFloat()
            )

            paint.color = Color.rgb(35, 135, 245)
            paint.style = Paint.Style.FILL

            canvas.drawRoundRect(
                rect,
                dp(6).toFloat(),
                dp(6).toFloat(),
                paint
            )

            val cx = width / 2f
            val cy = height / 2f
            val size = dp(13).toFloat()

            val path = Path().apply {
                moveTo(cx - size, cy - size * 0.65f)
                lineTo(cx + size, cy)
                lineTo(cx - size, cy + size * 0.65f)
                lineTo(cx - size * 0.5f, cy)
                close()
            }

            paint.color = Color.WHITE
            canvas.drawPath(path, paint)
        }
    }

    private inner class KeyboardSwitchView : View(this@GematriaImeService) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        init {
            contentDescription = "Switch keyboard"
            isClickable = true
            isFocusable = true
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val s = minOf(width, height) * 0.72f
            val left = (width - s) / 2f
            val top = (height - s * 0.65f) / 2f

            paint.color = Color.WHITE
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(1).toFloat()

            canvas.drawRoundRect(
                RectF(left, top, left + s, top + s * 0.65f),
                dp(3).toFloat(),
                dp(3).toFloat(),
                paint
            )

            paint.style = Paint.Style.FILL

            val keyW = s * 0.12f
            val keyH = s * 0.09f
            val gap = s * 0.08f

            for (row in 0..1) {
                for (col in 0..3) {
                    val x = left + s * 0.12f + col * (keyW + gap)
                    val y = top + s * 0.13f + row * (keyH + gap)

                    canvas.drawRoundRect(
                        x, y, x + keyW, y + keyH,
                        dp(1).toFloat(),
                        dp(1).toFloat(),
                        paint
                    )
                }
            }

            canvas.drawRoundRect(
                left + s * 0.3f,
                top + s * 0.48f,
                left + s * 0.7f,
                top + s * 0.55f,
                dp(2).toFloat(),
                dp(2).toFloat(),
                paint
            )
        }
    }

    private fun makeButton(
        text: String,
        size: Int,
        action: () -> Unit
    ): TextView {
        val button = TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            typeface = Typeface.DEFAULT
            gravity = Gravity.CENTER
            includeFontPadding = false
            setTextColor(Color.WHITE)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }

            background = GradientDrawable().apply {
                setColor(Color.rgb(35, 35, 35))
                cornerRadius = dp(6).toFloat()
                setStroke(dp(1), Color.rgb(65, 65, 65))
            }
        }

        val params = LinearLayout.LayoutParams(
            0, dp(37), 1f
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
