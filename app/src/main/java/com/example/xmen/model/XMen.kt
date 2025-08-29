package com.example.xmen.model

import androidx.annotation.DrawableRes
import io.realm.RealmObject
import org.bson.types.ObjectId
import io.realm.annotations.PrimaryKey
import io.realm.Realm

open class XMen(
    @PrimaryKey
    var id: ObjectId? = null,
    var nom: String? = null,
    @DrawableRes
    var idImage: Int? = null,
    var alias: String? = null,
    var description: String? = null,
    var power: String? = null,
    var confrerie:String?=null

) : RealmObject() {

    companion object {
        val ID = "id"
        val NOM = "nom"
        val IMAGE = "idImage"
        val ALIAS="alias"
        val DESCRIPTION="description"
        val POWER="power"
        val CONFRERIE="confrerie"

        // Méthode de création de XMen avec une image
        fun create(
            realm: Realm,
            nom: String,
            alias: String,
            description: String,
            power: String,
            confrerie:String,
            id: ObjectId = ObjectId(),
            idImage: Int // Assurez-vous de passer idImage
        ): ObjectId {
            val xmen = realm.createObject(XMen::class.java, id)
            xmen.nom = nom
            xmen.idImage = idImage
            xmen.alias=alias
            xmen.power=power
            xmen.description=description
            xmen.confrerie=confrerie
            return xmen.id ?: id
        }
    }
}
