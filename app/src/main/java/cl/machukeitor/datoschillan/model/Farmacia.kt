package cl.machukeitor.datoschillan.model

import com.google.gson.annotations.SerializedName

data class Farmacia(
    @SerializedName("fecha")                    val fecha: String,
    @SerializedName("local_id")                 val localId: String,
    @SerializedName("fk_region")                val fkRegion: String,
    @SerializedName("fk_comuna")                val fkComuna: String,
    @SerializedName("fk_localidad")             val fkLocalidad: String,
    @SerializedName("local_nombre")             val localNombre: String,
    @SerializedName("comuna_nombre")            val comunaNombre: String,
    @SerializedName("localidad_nombre")         val localidadNombre: String,
    @SerializedName("local_direccion")          val localDireccion: String,
    @SerializedName("funcionamiento_hora_apertura") val horaApertura: String,
    @SerializedName("funcionamiento_hora_cierre")   val horaCierre: String,
    @SerializedName("local_telefono")           val localTelefono: String,
    @SerializedName("local_lat")                val localLat: String,
    @SerializedName("local_lng")                val localLng: String,
    @SerializedName("funcionamiento_dia")       val funcionamientoDia: String
)
