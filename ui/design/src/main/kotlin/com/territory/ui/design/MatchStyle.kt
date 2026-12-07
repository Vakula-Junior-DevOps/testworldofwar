package com.territory.ui.design

/**
 * Геометрія матчу (GAME_DESIGN.md §9.3): розміри фігур, контурів і тексту.
 * Розмір вузла — у логічних одиницях поля (масштабується з мапою), решта — у dp.
 * Це таблиця стилю: числа тут і є її зміст.
 */
@Suppress("MagicNumber")
data class MatchStyle(
    val nodeSizeUnits: Float = 64f,
    val normalNodeRotationDeg: Float = -10f,
    val crossArmRatio: Float = 0.36f,
    val strokeDp: Float = 3f,
    val ochreOutlineDp: Float = 1f,
    val numberTextDp: Float = 17f,
    val crestDp: Float = 12f,
    val genBarHeightDp: Float = 3f,
    val genBarWidthRatio: Float = 0.5f,
    val fleetDotWidthDp: Float = 5f,
    val fleetDotHeightDp: Float = 3f,
    val fleetMaxDots: Int = 30,
    val fleetCloudRadiusDp: Float = 11f,
    val fleetNumberTextDp: Float = 11f,
    val fleetNumberOffsetDp: Float = 18f,
    val debugTextDp: Float = 12f,
)
