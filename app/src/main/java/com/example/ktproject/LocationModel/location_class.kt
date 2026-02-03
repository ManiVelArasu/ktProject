

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

class LocationModel : RealmObject {

    @PrimaryKey
    var id: ObjectId = ObjectId()

    var lat: Double = 0.0
    var lng: Double = 0.0
    var time: Long = 0
}

