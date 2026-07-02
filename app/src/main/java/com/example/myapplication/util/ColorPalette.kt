package com.example.myapplication.util

object ColorPalette {
    data class Swatch(val hex: String, val labelRu: String)

    val swatches: List<Swatch> = listOf(
        Swatch("#FF7043", "Тыква"),
        Swatch("#66BB6A", "Изумруд"),
        Swatch("#42A5F5", "Лазурь"),
        Swatch("#AB47BC", "Аметист"),
        Swatch("#FFCA28", "Янтарь"),
        Swatch("#26A69A", "Мята")
    )

    fun default(): Swatch = swatches.first()

    fun byHex(hex: String): Swatch =
        swatches.firstOrNull { it.hex.equals(hex, ignoreCase = true) } ?: default()
}
