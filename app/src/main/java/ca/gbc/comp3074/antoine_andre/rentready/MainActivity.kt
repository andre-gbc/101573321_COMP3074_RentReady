package ca.gbc.comp3074.antoine_andre.rentready

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import ca.gbc.comp3074.antoine_andre.rentready.ui.theme.RentReadyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RentReadyTheme {
                RentReadyApp()
            }
        }
    }
}

// Root composable holds state and switches screens.
@Composable
fun RentReadyApp() {
    var currentScreen by remember { mutableStateOf(Screen.HOME) }

    // The item shown on the Details screen.
    var selectedEquipment by remember { mutableStateOf<Equipment?>(null) }

    val context = LocalContext.current

    // Previews cannot open a database, so they use the sample list directly.
    val inPreview = LocalInspectionMode.current

    // Load the database once when the app starts.
    val equipment = remember {
        mutableStateListOf<Equipment>().apply {
            addAll(if (inPreview) sampleEquipment else RealmProvider.loadEquipment())
        }
    }
    val reservations = remember {
        mutableStateListOf<Reservation>().apply {
            if (!inPreview) {
                addAll(RealmProvider.loadReservations())
            }
        }
    }

    val reservationConfirmed = stringResource(R.string.toast_reservation_confirmed)
    val equipmentUnavailable = stringResource(R.string.toast_equipment_unavailable)
    val reservationCancelled = stringResource(R.string.toast_reservation_cancelled)

    // Re-query the database after a write so every screen shows fresh values.
    fun refreshEquipment() {
        equipment.clear()
        equipment.addAll(RealmProvider.loadEquipment())
    }

    fun refreshReservations() {
        reservations.clear()
        reservations.addAll(RealmProvider.loadReservations())
    }

    fun openDetails(item: Equipment) {
        selectedEquipment = item
        currentScreen = Screen.DETAILS
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppBackground,
        bottomBar = {
            // Details and Login screens have no bottom bar.
            if (currentScreen != Screen.DETAILS) {
                AppBottomBar(
                    selected = currentScreen,
                    onSelect = { currentScreen = it }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                Screen.HOME -> HomeScreen(
                    equipment = equipment,
                    onEquipmentClick = { openDetails(it) },
                    onProfileClick = { currentScreen = Screen.PROFILE }
                )

                Screen.DETAILS -> {
                    val item = selectedEquipment
                    if (item == null) {
                        // Safety net: go back to the catalogue if nothing is selected.
                        HomeScreen(
                            equipment = equipment,
                            onEquipmentClick = { openDetails(it) },
                            onProfileClick = { currentScreen = Screen.PROFILE }
                        )
                    } else {
                        DetailsScreen(
                            equipment = item,
                            onBack = { currentScreen = Screen.HOME },
                            onReserve = { startDate, endDate ->
                                // Saves the reservation and marks the item Reserved.
                                val saved = RealmProvider.reserve(item.id, startDate, endDate)
                                refreshEquipment()

                                if (saved) {
                                    refreshReservations()
                                    Toast.makeText(
                                        context,
                                        reservationConfirmed,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    currentScreen = Screen.RESERVATIONS
                                } else {
                                    Toast.makeText(
                                        context,
                                        equipmentUnavailable,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                    }
                }

                Screen.RESERVATIONS -> ReservationsScreen(
                    reservations = reservations,
                    onCancel = { reservation ->
                        // Deletes the reservation and frees the equipment.
                        RealmProvider.cancelReservation(reservation.id)
                        refreshReservations()
                        refreshEquipment()
                        Toast.makeText(
                            context,
                            reservationCancelled,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )

                Screen.RENTALS -> RentalsScreen()
                Screen.PROFILE -> ProfileScreen()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RentReadyPreview() {
    RentReadyTheme {
        RentReadyApp()
    }
}
