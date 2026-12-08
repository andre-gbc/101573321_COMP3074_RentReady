package ca.gbc.comp3074.antoine_andre.rentready

import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query

// Opens the local database once and keeps it for the whole app.
// Everything uses blocking calls, so there are no coroutines here.
object RealmProvider {

    private var realm: Realm? = null

    // Open the database the first time it is needed, then reuse it.
    fun getRealm(): Realm {
        realm?.let { return it }

        val configuration = RealmConfiguration.create(
            schema = setOf(
                EquipmentEntity::class,
                ReservationEntity::class,
                RentalEntity::class
            )
        )
        val openedRealm = Realm.open(configuration)

        // Fill the database with sample equipment only when it is empty.
        seedEquipmentIfEmpty(openedRealm)

        realm = openedRealm
        return openedRealm
    }

    private fun seedEquipmentIfEmpty(realm: Realm) {
        val existing = realm.query<EquipmentEntity>().find()
        if (existing.isNotEmpty()) return

        // One write block = one transaction: all items are saved, or none are.
        realm.writeBlocking {
            sampleEquipment.forEach { item ->
                copyToRealm(
                    EquipmentEntity().apply {
                        id = item.id
                        name = item.name
                        category = item.category
                        description = item.description
                        status = item.status
                        emoji = item.emoji
                    }
                )
            }
        }
    }

    // Copy database objects into plain data classes before returning them.
    fun loadEquipment(): List<Equipment> {
        val results = getRealm().query<EquipmentEntity>().find()
        return results
            .map { entity ->
                Equipment(
                    id = entity.id,
                    name = entity.name,
                    category = entity.category,
                    description = entity.description,
                    status = entity.status,
                    emoji = entity.emoji
                )
            }
            .sortedBy { it.name }
    }

    // Reservations are joined with their equipment so the card can show a name.
    fun loadReservations(): List<Reservation> {
        val realm = getRealm()

        // Copy the equipment names and emoji into a plain map first.
        val equipmentById = realm.query<EquipmentEntity>().find()
            .associate { it.id to (it.name to it.emoji) }

        return realm.query<ReservationEntity>().find()
            .map { entity ->
                val equipment = equipmentById[entity.equipmentId]
                Reservation(
                    id = entity.id,
                    equipmentId = entity.equipmentId,
                    name = equipment?.first ?: "",
                    emoji = equipment?.second ?: "📦",
                    startDate = entity.startDate,
                    endDate = entity.endDate
                )
            }
            .sortedBy { it.startDate }
    }

    // Active rentals are joined with their equipment, just like reservations.
    fun loadRentals(): List<Rental> {
        val realm = getRealm()

        val equipmentById = realm.query<EquipmentEntity>().find()
            .associate { it.id to (it.name to it.emoji) }

        return realm.query<RentalEntity>().find()
            .map { entity ->
                val equipment = equipmentById[entity.equipmentId]
                Rental(
                    id = entity.id,
                    equipmentId = entity.equipmentId,
                    name = equipment?.first ?: "",
                    emoji = equipment?.second ?: "📦",
                    startDate = entity.startDate,
                    endDate = entity.endDate
                )
            }
            .sortedBy { it.startDate }
    }

    // Move a reservation into the rentals list in one transaction.
    // The equipment stays Reserved while it is out on loan.
    // Returns true when the reservation was found and moved.
    fun pickUpReservation(reservationId: String): Boolean {
        val realm = getRealm()
        var pickedUp = false

        realm.writeBlocking {
            val reservation = query<ReservationEntity>("id == $0", reservationId)
                .first()
                .find() ?: return@writeBlocking

            copyToRealm(
                RentalEntity().apply {
                    id = "rental-${System.currentTimeMillis()}"
                    equipmentId = reservation.equipmentId
                    startDate = reservation.startDate
                    endDate = reservation.endDate
                }
            )

            // The reservation is no longer needed once the rental exists.
            delete(reservation)
            pickedUp = true
        }

        return pickedUp
    }

    // Delete a rental and make its equipment available again in one transaction.
    fun returnRental(rentalId: String) {
        val realm = getRealm()

        realm.writeBlocking {
            val rental = query<RentalEntity>("id == $0", rentalId)
                .first()
                .find() ?: return@writeBlocking

            val equipment = query<EquipmentEntity>("id == $0", rental.equipmentId)
                .first()
                .find()

            delete(rental)
            if (equipment != null) {
                equipment.status = "Available"
            }
        }
    }

    // Save a reservation and mark the equipment Reserved in one transaction.
    // Returns true when the reservation was saved.
    fun reserve(equipmentId: String, startDate: String, endDate: String): Boolean {
        val realm = getRealm()
        var saved = false

        realm.writeBlocking {
            // Look up the live object inside the write block before changing it.
            val equipment = query<EquipmentEntity>("id == $0", equipmentId).first().find()

            if (equipment != null && equipment.status != "Reserved") {
                equipment.status = "Reserved"

                copyToRealm(
                    ReservationEntity().apply {
                        id = "reservation-${System.currentTimeMillis()}"
                        this.equipmentId = equipmentId
                        this.startDate = startDate
                        this.endDate = endDate
                        status = "Reserved"
                    }
                )
                saved = true
            }
        }

        return saved
    }

    // Delete a reservation and make its equipment available again in one transaction.
    fun cancelReservation(reservationId: String) {
        val realm = getRealm()

        realm.writeBlocking {
            val reservation = query<ReservationEntity>("id == $0", reservationId)
                .first()
                .find() ?: return@writeBlocking

            val equipment = query<EquipmentEntity>("id == $0", reservation.equipmentId)
                .first()
                .find()

            delete(reservation)
            if (equipment != null) {
                equipment.status = "Available"
            }
        }
    }
}
