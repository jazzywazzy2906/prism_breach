package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Strictly enforced pure obsidian + developer hardware telemetry palette
val PureBlack = Color(0xFF000000)
val ElevatedCard = Color(0xFF0A0A0A)
val ElevatedSurfaceAlt = Color(0xFF121212)
val ChipSurface = Color(0xFF1F1F1F)

// 1px ring borders: rgba(255, 255, 255, 0.145) & subtle rgba(255, 255, 255, 0.08)
val RingBorder = Color(0x25FFFFFF)
val SubtleBorder = Color(0x14FFFFFF)

// Typography & contrast tokens
val PureWhite = Color(0xFFFFFFFF)
val SubTextWhite = Color(0xFFE7E7E7)
val MutedLabel = Color(0xFF999999)
val ButtonDarkText = Color(0xFF121212)

// Strict accent palette (no outside neon or rainbow colors)
val AccentBlue = Color(0xFF52A8FF)   // Active states, electrical telemetry, selected spans
val AccentGreen = Color(0xFF62C073)  // Positive energy generation, PASS/ARMED states
val AlertOffWhite = Color(0xFFEDEDED) // Tripwire breach / ALERT
