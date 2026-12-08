package ca.gbc.comp3074.antoine_andre.rentready

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Equipment Details: shows one item and lets the user pick rental dates.
@Composable
fun DetailsScreen(
    equipment: Equipment,
    onBack: () -> Unit,
    onReserve: (startDate: String, endDate: String) -> Unit
) {
    // The next seven days are offered as possible start dates.
    val startDays = remember { nextDaysIso(7) }
    var selectedStart by remember { mutableStateOf(startDays.first()) }
    var rentalLength by remember { mutableStateOf(1) }

    // A 1-day rental ends on the start date, a 2-day rental the day after, etc.
    val endDate = addDaysIso(selectedStart, rentalLength - 1)
    val isReserved = equipment.status == "Reserved"

    Column(modifier = Modifier.fillMaxSize()) {
        // Top bar: back button + title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = DarkText
                )
            }
            Text(
                stringResource(R.string.details_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
        }
        HorizontalDivider(thickness = 1.5.dp, color = BorderDark)

        // The content scrolls because the date buttons can make it tall.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Big image placeholder using the item's emoji.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(PlaceholderGray)
                    .border(1.5.dp, MutedText),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(equipment.emoji, fontSize = 64.sp)
                    Text(
                        equipment.category.uppercase(),
                        color = MutedText,
                        letterSpacing = 1.sp,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Category, name and availability
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        equipment.category.uppercase(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MutedText,
                        letterSpacing = 2.sp
                    )
                    Text(
                        equipment.name,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkText
                    )
                }
                StatusPill(equipment.status, reserved = isReserved)
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = AccentGray)
            Spacer(Modifier.height(14.dp))

            // Description
            Text(
                stringResource(R.string.details_description_label),
                fontWeight = FontWeight.Bold,
                color = DarkText,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                equipment.description,
                fontSize = 16.sp,
                color = MutedText
            )

            Spacer(Modifier.height(20.dp))

            // Rental information: start day and length
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PlaceholderGray)
                    .border(1.dp, MutedText)
                    .padding(16.dp)
            ) {
                Text(
                    stringResource(R.string.rental_information),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = DarkText,
                    letterSpacing = 1.sp
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    stringResource(R.string.details_start_day),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MutedText,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(8.dp))

                // Seven day buttons in a row that can scroll sideways.
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    startDays.forEach { day ->
                        ChoiceChip(
                            selected = selectedStart == day,
                            label = formatChipDate(day),
                            onClick = { selectedStart = day }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    stringResource(R.string.details_rental_length),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MutedText,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2, 3).forEach { length ->
                        ChoiceChip(
                            selected = rentalLength == length,
                            label = pluralStringResource(
                                R.plurals.rental_length,
                                length,
                                length
                            ),
                            onClick = { rentalLength = length }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = AccentGray)
                Spacer(Modifier.height(12.dp))

                // The dates that will be saved with the reservation.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = DarkText)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        formatDateRange(selectedStart, endDate),
                        color = DarkText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Reserved items cannot be reserved again.
            if (isReserved) {
                Text(
                    stringResource(R.string.details_unavailable),
                    color = MutedText,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(8.dp))
            }

            Button(
                onClick = { onReserve(selectedStart, endDate) },
                enabled = !isReserved,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkText,
                    contentColor = Color.White,
                    disabledContainerColor = AccentGray,
                    disabledContentColor = MutedText
                )
            ) {
                Text(
                    stringResource(R.string.reserve_button),
                    fontSize = 18.sp,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}
