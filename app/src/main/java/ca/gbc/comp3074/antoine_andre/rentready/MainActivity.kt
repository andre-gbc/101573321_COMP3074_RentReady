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
    val context = LocalContext.current

    // Previews cannot open a database or read preferences, so they skip both.
    val inPreview = LocalInspectionMode.current

    // First launch shows Login. After that the saved name opens Home directly.
    var currentScreen by remember {
        mutableStateOf(
            if (inPreview || Prefs.isLoggedIn(context)) Screen.HOME else Screen.LOGIN
        )
    }

    // The item shown on the Details screen.
    var selectedEquipment by remember { mutableStateOf<Equipment?>(null) }

    // The list/grid choice is remembered between launches.
    var isGrid by remember {
        mutableStateOf(if (inPreview) false else Prefs.isGrid(context))
    }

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
    val rentals = remember {
        mutableStateListOf<Rental>().apply {
            if (!inPreview) {
                addAll(RealmProvider.loadRentals())
            }
        }
    }

    // Messages are read once here and reused by the click handlers.
    val reservationConfirmed = stringResource(R.string.toast_reservation_confirmed)
    val equipmentUnavailable = stringResource(R.string.toast_equipment_unavailable)
    val reservationCancelled = stringResource(R.string.toast_reservation_cancelled)
    val equipmentPickedUp = stringResource(R.string.toast_picked_up)
    val pickUpFailed = stringResource(R.string.toast_pickup_failed)
    val equipmentReturned = stringResource(R.string.toast_returned)
    val profileSaved = stringResource(R.string.toast_profile_saved)
    val loggedOut = stringResource(R.string.toast_logged_out)

    // Re-query the database after a write so every screen shows fresh values.
    fun refreshEquipment() {
        equipment.clear()
        equipment.addAll(RealmProvider.loadEquipment())
    }

    fun refreshReservations() {
        reservations.clear()
        reservations.addAll(RealmProvider.loadReservations())
    }

    fun refreshRentals() {
        rentals.clear()
        rentals.addAll(RealmProvider.loadRentals())
    }

    fun openDetails(item: Equipment) {
        selectedEquipment = item
        currentScreen = Screen.DETAILS
    }

    // The bottom bar is hidden on screens that are not one of its four tabs.
    val showBottomBar = currentScreen != Screen.DETAILS &&
        currentScreen != Screen.LOGIN &&
        currentScreen != Screen.EDIT_PROFILE

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppBackground,
        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(
                    selected = currentScreen,
                    onSelect = { currentScreen = it }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                Screen.LOGIN -> LoginScreen(
                    initialName = "",
                    initialEmail = "",
                    isEdit = false,
                    onBack = { },
                    onSubmit = { name, email ->
                        // The details stay on this device in SharedPreferences.
                        Prefs.saveUser(context, name, email)
                        currentScreen = Screen.HOME
                    }
                )

                Screen.HOME -> HomeScreen(
                    equipment = equipment,
                    isGrid = isGrid,
                    onToggleGrid = {
                        isGrid = !isGrid
                        if (!inPreview) {
                            Prefs.setGrid(context, isGrid)
                        }
                    },
                    onEquipmentClick = { openDetails(it) },
                    onProfileClick = { currentScreen = Screen.PROFILE }
                )

                Screen.DETAILS -> {
                    val item = selectedEquipment
                    if (item == null) {
                        // Safety net: go back to the catalogue if nothing is selected.
                        HomeScreen(
                            equipment = equipment,
                            isGrid = isGrid,
                            onToggleGrid = {
                                isGrid = !isGrid
                                if (!inPreview) {
                                    Prefs.setGrid(context, isGrid)
                                }
                            },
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
                    onPickUp = { reservation ->
                        // Moves the reservation into the rentals list.
                        val pickedUp = RealmProvider.pickUpReservation(reservation.id)
                        refreshReservations()
                        refreshRentals()

                        if (pickedUp) {
                            Toast.makeText(context, equipmentPickedUp, Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, pickUpFailed, Toast.LENGTH_SHORT).show()
                        }
                    },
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

                Screen.RENTALS -> RentalsScreen(
                    rentals = rentals,
                    onReturn = { rental ->
                        // Deletes the rental and frees the equipment.
                        RealmProvider.returnRental(rental.id)
                        refreshRentals()
                        refreshEquipment()
                        Toast.makeText(context, equipmentReturned, Toast.LENGTH_SHORT).show()
                    }
                )

                Screen.PROFILE -> ProfileScreen(
                    name = if (inPreview) "" else Prefs.getName(context),
                    email = if (inPreview) "" else Prefs.getEmail(context),
                    onEdit = { currentScreen = Screen.EDIT_PROFILE },
                    onLogout = {
                        // Clearing the name sends the next launch back to Login.
                        Prefs.logout(context)
                        Toast.makeText(context, loggedOut, Toast.LENGTH_SHORT).show()
                        currentScreen = Screen.LOGIN
                    }
                )

                Screen.EDIT_PROFILE -> LoginScreen(
                    initialName = if (inPreview) "" else Prefs.getName(context),
                    initialEmail = if (inPreview) "" else Prefs.getEmail(context),
                    isEdit = true,
                    onBack = { currentScreen = Screen.PROFILE },
                    onSubmit = { name, email ->
                        Prefs.saveUser(context, name, email)
                        Toast.makeText(context, profileSaved, Toast.LENGTH_SHORT).show()
                        currentScreen = Screen.PROFILE
                    }
                )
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
