package ca.gbc.comp3074.antoine_andre.rentready

import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

val AppBackground = Color(0xFFF1F1F1)
val CardWhite = Color(0xFFFFFFFF)
val DarkText = Color(0xFF111111)
val MutedText = Color(0xFF55555F)
val BorderDark = Color(0xFF3A3A44)
val PlaceholderGray = Color(0xFFDDDDE2)
val AccentGray = Color(0xFFCFCFD6)

// One piece of equipment shown in the catalogue.
// "id" is used by the database and by reservations.
data class Equipment(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val status: String,
    val emoji: String
)

// Plain version of a reservation, used by the screens.
data class Reservation(
    val id: String,
    val equipmentId: String,
    val name: String,
    val emoji: String,
    val startDate: String,
    val endDate: String
)

// Plain version of an active rental, used by the screens.
data class Rental(
    val id: String,
    val equipmentId: String,
    val name: String,
    val emoji: String,
    val startDate: String,
    val endDate: String
)

// Sample catalogue: 10 items spread across the three categories.
// This list is only used to fill the database on the very first launch.
val sampleEquipment = listOf(
    Equipment(
        "dslr-camera",
        "DSLR Camera",
        "Cameras",
        "A 24 megapixel DSLR with a standard zoom lens. Great for photo assignments and video projects.",
        "Available",
        "📷"
    ),
    Equipment(
        "mirrorless-camera",
        "Mirrorless Camera",
        "Cameras",
        "Compact mirrorless body with 4K video and fast autofocus. Easy to carry around campus.",
        "Available",
        "📸"
    ),
    Equipment(
        "action-camera",
        "Action Camera",
        "Cameras",
        "Waterproof action camera for outdoor shoots. Includes a mount and a carrying case.",
        "Available",
        "🎥"
    ),
    Equipment(
        "tripod",
        "Tripod",
        "Cameras",
        "Adjustable aluminium tripod that keeps your shots steady in low light.",
        "Available",
        "📐"
    ),
    Equipment(
        "microphone",
        "Microphone",
        "Audio",
        "Cardioid condenser microphone for interviews, podcasts and voice-over work.",
        "Reserved",
        "🎙️"
    ),
    Equipment(
        "field-recorder",
        "Field Recorder",
        "Audio",
        "Portable audio recorder with two inputs and 32 GB of built-in storage.",
        "Available",
        "🎚️"
    ),
    Equipment(
        "studio-headphones",
        "Studio Headphones",
        "Audio",
        "Closed-back headphones for monitoring audio without background noise.",
        "Available",
        "🎧"
    ),
    Equipment(
        "laptop",
        "Laptop",
        "Computers",
        "14-inch laptop with 16 GB of RAM for editing and coursework on the go.",
        "Available",
        "💻"
    ),
    Equipment(
        "tablet",
        "Tablet",
        "Computers",
        "10-inch tablet with a stylus for notes, sketches and presentations.",
        "Available",
        "📱"
    ),
    Equipment(
        "portable-monitor",
        "Portable Monitor",
        "Computers",
        "15-inch USB-C monitor that adds a second screen anywhere.",
        "Available",
        "🖥️"
    )
)

// --- Date helpers ---------------------------------------------------------
// Dates are saved as text in the "yyyy-MM-dd" format so they sort correctly.
// SimpleDateFormat and Calendar work on every Android version we support.

private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
private val displayFormat = SimpleDateFormat("MMM d, yyyy", Locale.US)
private val chipFormat = SimpleDateFormat("EEE, MMM d", Locale.US)

// The next "count" days, starting today, as "yyyy-MM-dd" strings.
fun nextDaysIso(count: Int): List<String> {
    val days = mutableListOf<String>()
    val calendar = Calendar.getInstance()
    repeat(count) {
        days.add(isoFormat.format(calendar.time))
        calendar.add(Calendar.DAY_OF_YEAR, 1)
    }
    return days
}

// Add a number of days to an ISO date and return a new ISO date.
fun addDaysIso(startIso: String, daysToAdd: Int): String {
    val calendar = Calendar.getInstance()
    calendar.time = isoFormat.parse(startIso) ?: Date()
    calendar.add(Calendar.DAY_OF_YEAR, daysToAdd)
    return isoFormat.format(calendar.time)
}

// "2026-12-08" -> "Dec 8, 2026"
fun formatIsoDate(iso: String): String =
    isoFormat.parse(iso)?.let { displayFormat.format(it) } ?: iso

// "2026-12-08" -> "Tue, Dec 8" (used on the date chips)
fun formatChipDate(iso: String): String =
    isoFormat.parse(iso)?.let { chipFormat.format(it) } ?: iso

// "2026-12-08" + "2026-12-10" -> "Dec 8, 2026 – Dec 10, 2026"
fun formatDateRange(startIso: String, endIso: String): String =
    "${formatIsoDate(startIso)} – ${formatIsoDate(endIso)}"

enum class Screen { LOGIN, HOME, DETAILS, RESERVATIONS, RENTALS, PROFILE, EDIT_PROFILE }
