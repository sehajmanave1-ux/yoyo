package com.example.models

import kotlinx.serialization.Serializable

@Serializable
data class ChatMessage(
    val id: String,
    val sender: String, // "me" or "alex"
    val text: String,
    val timestamp: String,
    val imageUrl: String? = null,
    val imageCaption: String? = null,
    val linkDomain: String? = null,
    val linkTitle: String? = null,
    val linkDesc: String? = null
)

@Serializable
data class ClipboardItem(
    val id: String,
    val text: String,
    val pinned: Boolean,
    val createdAt: Long
)

@Serializable
data class KeyboardSettings(
    val blurEnabled: Boolean = true,
    val blurRadius: Int = 22,
    val blurSaturation: Int = 155,
    val tintPreset: String = "auto",
    val tintOpacity: Float = 0.46f,
    val keycapOpacity: Float = 0.54f,
    val keycapAuraIntensity: Int = 62,
    val showKeyBorders: Boolean = true,
    val keyStyleMode: String = "faded",
    val themeMode: String = "light",
    val wallpaperId: String = "alpine-dusk",

    val keycapShape: String = "rounded",
    val keycapDepthPx: Int = 2,
    val keycapScale: Float = 1.0f,
    val keycapBlurPx: Int = 8,
    val keycapSaturation: Int = 160,
    val keycapGradientAngle: Int = 135,
    val keyBorderWidthPx: Float = 1.0f,
    val keyBorderOpacity: Float = 0.34f,
    val keyFontWeight: String = "medium",
    val keyFontScale: Float = 1.0f,
    val useCustomKeyColors: Boolean = false,
    val customKeyHex: String = "#ffffff",
    val customModifierHex: String = "#dbe4f5",
    val customAccentHex: String = "#2563eb",
    val activeAuraThemeId: String? = "nad-aura",

    val waveBlurIntensity: Int = 18,
    val waveAuraColor: String = "violet",
    val waveSpeedMs: Int = 1400,
    val waveCurve: String = "fluid",

    val whisperflowMode: String = "clean",

    val showNumberRow: Boolean = true,
    val keyboardHeight: String = "normal",
    val alphaKeyHeightPx: Int = 45,
    val alphaKeyGapPx: Int = 4,
    val bottomRowHeightPx: Int = 46,
    val bottomRowGapPx: Int = 5,
    val spacebarWidthWeight: Float = 4.1f,
    val emojiKeyWidthWeight: Float = 1.0f,
    val bottomUtilityWidthWeight: Float = 1.15f,
    val keyCornerRadiusPx: Int = 8,
    val oneHandedMode: String = "off",
    val popupOnKeypress: Boolean = true,
    val longPressDelayMs: Long = 360,
    val soundOnKeypress: Boolean = true,
    val soundVolume: Int = 45,
    val hapticFeedback: Boolean = true,

    val showSuggestions: Boolean = true,
    val autoCorrect: Boolean = true,
    val autoCapitalize: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val blockOffensiveWords: Boolean = true,
    val personalDictionary: List<String> = listOf("BlurBoard", "Nad", "Jetpack", "Gboard"),

    val clipboardEnabled: Boolean = true
)
