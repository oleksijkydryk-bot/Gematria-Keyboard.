package com.gematria.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class GematriaImeService : InputMethodService() {

    private var englishMode = false
    private var pending = ""

    private val runeMap = mapOf(
        "F" to "ᚠ", "U" to "ᚢ", "V" to "ᚢ",
        "TH" to "ᚦ", "O" to "ᚩ", "R" to "ᚱ",
        "C" to "ᚳ", "K" to "ᚳ", "G" to "ᚷ",
        "W" to "ᚹ", "H" to "ᚻ", "N" to "ᚾ",
        "I" to "ᛁ", "J" to "ᛄ", "EO" to "ᛇ",
        "P" to "ᛈ", "X" to "ᛉ", "S" to "ᛋ",
        "T" to "ᛏ", "B" to "ᛒ", "E" to "ᛖ",
        "M" to "ᛗ", "L" to "ᛚ", "NG" to "ᛝ",
        "ING" to "ᛝ", "OE" to "ᛟ", "D" to "ᛞ",
        "A" to "ᚪ", "AE" to "ᚫ", "Y" to "ᚣ",
        "IA" to "ᛡ", "IO" to "ᛡ", "EA" to "ᛠ"
    )

    override fun onCreateInputView(): View {
        return buildKeyboard()
    }

    private fun buildKeyboard(): View {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(4, 6, 4, 6)
        root.setBackgroundColor(Color.rgb(28, 28, 32))

        val mode = Button(this)
        mode.text = if (englishMode) "ENGLISH → RUNES" else "RUNIC KEYS"
        mode.setOnClickListener {
            flushPending()
            englishMode = !englishMode
            setInputView(buildKeyboard())
        }
        root.addView(mode)

        val rows = listOf(
            listOf("F", "U", "TH", "O", "R", "C", "G"),
            listOf("W", "H", "N", "I", "J", "EO", "P"),
            listOf("X", "S", "T", "B", "E", "M", "L"),
            listOf("NG", "OE", "D", "A", "AE", "Y", "IA"),
            listOf("IO", "EA")
        )

        for (row in rows) {
            val line = LinearLayout(this)
            line.orientation = LinearLayout.HORIZONTAL
            for (key in row) {
                val button = keyButton(key)
                line.addView(button, LinearLayout.LayoutParams(0, 54, 1f))
            }
            root.addView(line)
        }

        val controls = LinearLayout(this)
        controls.orientation = LinearLayout.HORIZONTAL

        controls.addView(keyButton("•"), LinearLayout.LayoutParams(0, 54, 1f))
        controls.addView(keyButton("SPACE"), LinearLayout.LayoutParams(0, 54, 1f))
        controls.addView(keyButton("⊹"), LinearLayout.LayoutParams(0, 54, 1f))
        controls.addView(keyButton("⌫"), LinearLayout.LayoutParams(0, 54, 1f))
        root.addView(controls)

        return root
    }

    private fun keyButton(key: String): Button {
        val button = Button(this)
        button.text = when {
            key == "SPACE" -> "␠"
            key == "⌫" -> "⌫"
            englishMode && runeMap.containsKey(key) -> key
            else -> runeMap[key] ?: key
        }
        button.textSize = 20f
        button.setPadding(0, 0, 0, 0)

        button.setOnClickListener {
            when (key) {
                "SPACE" -> {
                    flushPending()
                    currentInputConnection?.commitText(" ", 1)
                }
                "•", "⊹" -> {
                    flushPending()
                    currentInputConnection?.commitText(key, 1)
                }
                "⌫" -> {
                    if (pending.isNotEmpty()) {
                        pending = pending.dropLast(1)
                    } else {
                        currentInputConnection?.deleteSurroundingText(1, 0)
                    }
                }
                else -> {
                    if (englishMode) {
                        typeEnglish(key)
                    } else {
                        currentInputConnection?.commitText(runeMap[key] ?: key, 1)
                    }
                }
            }
        }
        return button
    }

    private fun typeEnglish(key: String) {
        pending += key
        val candidates = runeMap.keys.filter { it.startsWith(pending) }

        if (candidates.isEmpty()) {
            val last = pending.dropLast(1)
            if (last.isNotEmpty()) {
                convertAndCommit(last)
            }
            pending = key
            val newCandidates = runeMap.keys.filter { it.startsWith(pending) }
            if (newCandidates.isEmpty()) {
                convertAndCommit(pending)
                pending = ""
            }
            return
        }

        val exact = runeMap[pending]
        val longer = candidates.any { it.length > pending.length }

        if (exact != null && !longer) {
            currentInputConnection?.commitText(exact, 1)
            pending = ""
        }
    }

    private fun flushPending() {
        if (pending.isNotEmpty()) {
            convertAndCommit(pending)
            pending = ""
        }
    }

    private fun convertAndCommit(text: String) {
        var rest = text
        while (rest.isNotEmpty()) {
            val match = runeMap.keys
                .filter { rest.startsWith(it) }
                .maxByOrNull { it.length }

            if (match != null) {
                currentInputConnection?.commitText(runeMap[match] ?: match, 1)
                rest = rest.drop(match.length)
            } else {
                currentInputConnection?.commitText(rest.take(1), 1)
                rest = rest.drop(1)
            }
        }
    }
}
