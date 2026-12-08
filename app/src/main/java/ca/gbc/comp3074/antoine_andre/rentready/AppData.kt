package ca.gbc.comp3074.antoine_andre.rentready

import androidx.compose.ui.graphics.Color

val AppBackground = Color(0xFFF1F1F1)
val CardWhite = Color(0xFFFFFFFF)
val DarkText = Color(0xFF111111)
val MutedText = Color(0xFF55555F)
val BorderDark = Color(0xFF3A3A44)
val PlaceholderGray = Color(0xFFDDDDE2)
val AccentGray = Color(0xFFCFCFD6)

// One piece of equipment shown in the catalogue.
// "category" is used by the filter buttons and "description" is shown on Details.
data class Equipment(
    val name: String,
    val category: String,
    val description: String,
    val status: String,
    val emoji: String
)

data class Reservation(val name: String, val dates: String, val emoji: String)

// Sample catalogue: 10 items spread across the three categories.
val sampleEquipment = listOf(
    Equipment(
        "DSLR Camera",
        "Cameras",
        "A 24 megapixel DSLR with a standard zoom lens. Great for photo assignments and video projects.",
        "Available",
        "📷"
    ),
    Equipment(
        "Mirrorless Camera",
        "Cameras",
        "Compact mirrorless body with 4K video and fast autofocus. Easy to carry around campus.",
        "Available",
        "📸"
    ),
    Equipment(
        "Action Camera",
        "Cameras",
        "Waterproof action camera for outdoor shoots. Includes a mount and a carrying case.",
        "Available",
        "🎥"
    ),
    Equipment(
        "Tripod",
        "Cameras",
        "Adjustable aluminium tripod that keeps your shots steady in low light.",
        "Available",
        "📐"
    ),
    Equipment(
        "Microphone",
        "Audio",
        "Cardioid condenser microphone for interviews, podcasts and voice-over work.",
        "Reserved",
        "🎙️"
    ),
    Equipment(
        "Field Recorder",
        "Audio",
        "Portable audio recorder with two inputs and 32 GB of built-in storage.",
        "Available",
        "🎚️"
    ),
    Equipment(
        "Studio Headphones",
        "Audio",
        "Closed-back headphones for monitoring audio without background noise.",
        "Available",
        "🎧"
    ),
    Equipment(
        "Laptop",
        "Computers",
        "14-inch laptop with 16 GB of RAM for editing and coursework on the go.",
        "Available",
        "💻"
    ),
    Equipment(
        "Tablet",
        "Computers",
        "10-inch tablet with a stylus for notes, sketches and presentations.",
        "Available",
        "📱"
    ),
    Equipment(
        "Portable Monitor",
        "Computers",
        "15-inch USB-C monitor that adds a second screen anywhere.",
        "Available",
        "🖥️"
    )
)

enum class Screen { HOME, DETAILS, RESERVATIONS, RENTALS, PROFILE }