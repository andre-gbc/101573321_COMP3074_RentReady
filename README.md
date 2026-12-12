# RentReady

RentReady is a local Android equipment-rental app built for the COMP3074 project. Students can browse a catalogue of cameras, audio gear, and computers, reserve an item for specific dates, pick it up, and return it.

Everything is stored on the device:

- **Realm** stores equipment, reservations, and rentals.
- **SharedPreferences** stores the user's name, email, and Home list/grid choice.

There is no backend, network call, account service, or cloud sync in this app.

---

## Features

### Catalogue
- 10 sample items across three categories:
  - **Cameras:** DSLR Camera, Mirrorless Camera, Action Camera, Tripod
  - **Audio:** Microphone, Field Recorder, Studio Headphones
  - **Computers:** Laptop, Tablet, Portable Monitor
- Category filters: **All** (default), **Cameras**, **Audio**, **Computers**
- Search by equipment name
- Category and search filters work together
- Item count with correct singular/plural wording
- Empty state when nothing matches
- **List** and **two-column grid** views, with the choice saved between launches
- Available / Reserved status badge on every card

### Equipment details
- Shows the selected item's name, category, description, emoji, and status
- Start-day buttons for the next 7 days
- Rental-length buttons for 1, 2, or 3 days
- Calculated end date and full date-range preview
- Reserve button is disabled when the item is already reserved
- Scrollable layout so the date controls fit on smaller screens

### Reservations
- List of reservations with equipment name, emoji, dates, and status
- **PICK UP** moves a reservation into the rentals list
- **CANCEL** deletes the reservation and frees the equipment
- Empty state and helpful hint
- Toast messages for each action

### Rentals
- List of active rentals with equipment name, emoji, dates, and status
- **RETURN** deletes the rental and makes the equipment Available again
- Empty state and hint
- Toast message on return

### Local login and profile
- Login screen appears on first launch
- Name and email are required before continuing
- **USE SAMPLE ACCOUNT** fills in demo details for quick testing:
  - Name: `Sample Student`
  - Email: `student@example.com`
- Later launches skip Login while a name is saved
- Profile shows the saved name and email
- **EDIT PROFILE** reuses the login form with the saved values filled in
- **LOGOUT** clears the name and email and returns to Login
- Grid/list preference is kept after logout

---

## Screens

| Screen | Purpose | Bottom bar |
|---|---|---|
| `LOGIN` | First-launch sign-in form | Hidden |
| `HOME` | Equipment catalogue, filters, search, grid/list toggle | Shown |
| `DETAILS` | One item, rental dates, Reserve action | Hidden |
| `RESERVATIONS` | Reserved items with Pick up and Cancel | Shown |
| `RENTALS` | Active rentals with Return | Shown |
| `PROFILE` | Saved account details, Edit, Logout | Shown |
| `EDIT_PROFILE` | Edit name and email | Hidden |

Navigation is intentionally simple: a single `Screen` enum and a `when` block inside `RentReadyApp`. There is no Navigation Compose.

---

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | Single activity, state in composables |
| Local database | Realm (`com.infomaniak.realm.kotlin` 3.2.9) |
| Small settings | Android `SharedPreferences` |
| Dates | `SimpleDateFormat` + `Calendar` |
| Build | Gradle 9.6, AGP 9.4.1, Kotlin 2.2.10 |
| SDK | compileSdk / targetSdk 37, minSdk 24 |

### Why the Realm fork?

The official `io.realm.kotlin` 3.0.0 plugin crashes at compile time with Kotlin 2.2.10. This project uses Infomaniak's Realm 3.2.9 fork instead, which supports Kotlin 2.2.10.

The fork keeps the same `io.realm.kotlin` API and package names, so the app code is standard Realm. Only the Maven coordinates and Gradle plugin ID differ:

- Plugin: `com.infomaniak.realm.kotlin`
- Library: `com.infomaniak.realm.kotlin:library-base:3.2.9`

Realm's library is compiled for Java 17, so the app also targets Java 17.

---

## Project structure

```
app/src/main/java/ca/gbc/comp3074/antoine_andre/rentready/
├── MainActivity.kt        Activity, app state, screen switching, actions
├── AppData.kt             Data classes, sample catalogue, palette, date helpers
├── Components.kt          Bottom bar, image placeholder, status pill, choice chip
├── HomeScreen.kt          Catalogue, filters, search, list/grid cards
├── DetailsScreen.kt       Per-item details and date selection
├── ReservationsScreen.kt  Reservation list, Pick up, Cancel
├── RentalsScreen.kt       Active rental list and Return
├── LoginScreen.kt         First-login form and Edit Profile form
├── ProfileScreen.kt       Saved account details, Edit, Logout
├── Prefs.kt               SharedPreferences helper
├── RealmModels.kt         EquipmentEntity, ReservationEntity, RentalEntity
├── RealmProvider.kt       Realm setup, seeding, reads, and write transactions
└── ui/theme/              Material 3 theme files
```

All user-facing text lives in `app/src/main/res/values/strings.xml`.

---

## Build and run

### Requirements
- Android Studio
- JDK 17
- Android SDK with API 37 installed
- An emulator or device running Android 7.0 (API 24) or newer

### Android Studio
1. Open the project root folder.
2. Wait for Gradle sync to finish.
3. Select the `app` run configuration.
4. Choose an emulator or connected device.
5. Click **Run**.

### Command line

```bash
# Build the debug APK
./gradlew :app:assembleDebug

# Build and install on a running emulator/device
./gradlew :app:installDebug
```

The debug APK is written to:

```
app/build/outputs/apk/debug/app-debug.apk
```

---

## How to test

1. **First launch**
   - Clear app data or uninstall the app first.
   - The **Sign in** screen should appear.
   - CONTINUE stays disabled until both fields have text.
   - Tap **USE SAMPLE ACCOUNT**, then **CONTINUE**.

2. **Catalogue**
   - **All** should show 10 items.
   - **Cameras** shows 4, **Audio** shows 3, **Computers** shows 3.
   - Type `cam` in search while **All** is selected; only camera-related names remain.
   - Tap **GRID** to switch to two columns, then **LIST** to switch back.

3. **Reserve**
   - Open an available item.
   - Pick a start day and a length of 1, 2, or 3 days.
   - Confirm the date range is correct.
   - Tap **RESERVE**.
   - The item should appear on Reservations and show **Reserved** on Home.

4. **Pick up**
   - On Reservations, tap **PICK UP**.
   - The reservation disappears and the equipment appears under **Rentals** with status **Active**.
   - Home should still show the item as **Reserved** while it is out.

5. **Return**
   - On Rentals, tap **RETURN**.
   - The rental disappears and the equipment is **Available** again on Home.

6. **Cancel**
   - Reserve another item, then tap **CANCEL** on its reservation card.
   - The equipment should be **Available** again.

7. **Reserved item**
   - The Microphone starts as **Reserved** in the sample data.
   - Open it to see the unavailable message and the disabled Reserve button.

8. **Profile**
   - Open Profile and confirm the saved name and email.
   - Tap **EDIT PROFILE**, change the name, and save.
   - Tap **LOGOUT**; the Login screen should return.

9. **Persistence**
   - Force-stop the app and reopen it after logging in.
   - It should open directly to Home.
   - The grid/list choice should be unchanged.
   - Reservations and rentals should still be present.
   - Force-stop after logging out and reopen; Login should appear again.

---

## Data model

### Realm entities

| Entity | Fields |
|---|---|
| `EquipmentEntity` | `id`, `name`, `category`, `description`, `status`, `emoji` |
| `ReservationEntity` | `id`, `equipmentId`, `startDate`, `endDate`, `status` |
| `RentalEntity` | `id`, `equipmentId`, `startDate`, `endDate` |

- `id` is the primary key on each entity.
- Dates are stored as `yyyy-MM-dd` text so they sort correctly.
- The equipment table is seeded once, only when it is empty.
- Screens receive plain `Equipment`, `Reservation`, and `Rental` objects, not live Realm references.

### SharedPreferences

File: `rentready_prefs`

| Key | Meaning |
|---|---|
| `name` | Saved user name |
| `email` | Saved user email |
| `grid` | Home view choice (`false` = list, `true` = grid) |


