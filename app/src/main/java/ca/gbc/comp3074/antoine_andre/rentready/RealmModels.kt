package ca.gbc.comp3074.antoine_andre.rentready

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey

// Database objects. They are named with the "Entity" suffix so they are easy
// to tell apart from the plain data classes used by the screens.
// Every property needs a default value so Realm can create the object.

class EquipmentEntity : RealmObject {
    @PrimaryKey
    var id: String = ""
    var name: String = ""
    var category: String = ""
    var description: String = ""
    var status: String = ""
    var emoji: String = ""
}

class ReservationEntity : RealmObject {
    @PrimaryKey
    var id: String = ""
    var equipmentId: String = ""
    var startDate: String = ""
    var endDate: String = ""
    var status: String = ""
}

class RentalEntity : RealmObject {
    @PrimaryKey
    var id: String = ""
    var equipmentId: String = ""
    var startDate: String = ""
    var endDate: String = ""
}
