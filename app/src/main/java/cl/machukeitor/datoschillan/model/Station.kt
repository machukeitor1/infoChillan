package cl.machukeitor.datoschillan.model

import com.google.gson.annotations.SerializedName

data class Station(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("key") val key: String,
    @SerializedName("latitud") val latitud: Double,
    @SerializedName("longitud") val longitud: Double,
    @SerializedName("comuna") val comuna: String,
    @SerializedName("red") val red: String?,
    @SerializedName("region") val region: String,
    @SerializedName("regionindex") val regionIndex: Int,
    @SerializedName("calificacion") val calificacion: String,
    @SerializedName("empresa") val empresa: String,
    @SerializedName("realtime") val realtime: List<Parameter>
)

data class Parameter(
    @SerializedName("code") val code: String,
    @SerializedName("name") val name: String,
    @SerializedName("datetime") val datetime: String,
    @SerializedName("tableRow") val tableRow: TableRow?
)

data class TableRow(
    @SerializedName("color") val color: String,
    @SerializedName("status") val status: String,
    @SerializedName("statuscode") val statusCode: Int,
    @SerializedName("datetime") val datetime: String,
    @SerializedName("parameter") val parameter: String,
    @SerializedName("movil") val movil: String?,
    @SerializedName("value") val value: Double?,
    @SerializedName("unit") val unit: String,
    @SerializedName("icap") val icap: Int?,
    @SerializedName("icapText") val icapText: String?
)
