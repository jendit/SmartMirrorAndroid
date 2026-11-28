package de.jendit.smartmirror.data.vgn

import com.google.gson.annotations.SerializedName

data class VgnApiResponse(
    @SerializedName(value = "Metadata", alternate = ["metadata"])
    val Metadata: Metadata? = null,
    @SerializedName(value = "Haltestellenname", alternate = ["haltestellenname"])
    val Haltestellenname: String? = "",
    @SerializedName(value = "VAGKennung", alternate = ["vagKennung"])
    val VAGKennung: String? = "",
    @SerializedName(value = "VGNKennung", alternate = ["vgnKennung"])
    val VGNKennung: Int = 0,
    @SerializedName(value = "Abfahrten", alternate = ["abfahrten"])
    val Abfahrten: List<Abfahrt>? = emptyList(),
    @SerializedName(value = "Sonderinformationen", alternate = ["sonderinformationen"])
    val Sonderinformationen: List<String>? = emptyList()
)

data class VgnStopsResponse(
    @SerializedName(value = "Metadata", alternate = ["metadata"])
    val Metadata: Metadata? = null,
    @SerializedName(value = "Haltestellen", alternate = ["haltestellen"])
    val Haltestellen: List<VgnStop>? = emptyList()
)

data class VgnStop(
    @SerializedName(value = "Haltestellenname", alternate = ["haltestellenname"])
    val Haltestellenname: String = "",
    @SerializedName(value = "VAGKennung", alternate = ["vagKennung"])
    val VAGKennung: String? = "",
    @SerializedName(value = "VGNKennung", alternate = ["vgnKennung"])
    val VGNKennung: Int = 0,
    @SerializedName(value = "Produkte", alternate = ["produkte"])
    val Produkte: String? = null
)

data class Metadata(
    @SerializedName(value = "Version", alternate = ["version"])
    val Version: String = "",
    @SerializedName(value = "Timestamp", alternate = ["timestamp"])
    val Timestamp: String = ""
)

data class Abfahrt(
    val Linienname: String,
    val Haltepunkt: String = "",
    val Richtung: String,
    val Richtungstext: String,
    val AbfahrtszeitSoll: String,
    val AbfahrtszeitIst: String,
    val Produkt: String = "Bus",
    val Longitude: Double = 0.0,
    val Latitude: Double = 0.0,
    val Fahrtnummer: Long = 0L,
    val Betriebstag: String = "",
    val Fahrtartnummer: Int = 0,
    val Fahrzeugnummer: String = "",
    val Besetzgrad: String = "",
    val Prognose: Boolean = false,
    val HaltesteigText: String = ""
)
