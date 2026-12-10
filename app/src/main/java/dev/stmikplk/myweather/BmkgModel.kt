package dev.stmikplk.myweather

import com.google.gson.annotations.SerializedName

data class BmkgCuacaResponse(
    val lokasi: LokasiInfo,
    val data: List<DataWilayah>
)

data class LokasiInfo(
    val adm1: String,
    val adm2: String,
    val adm3: String,
    val adm4: String,
    val provinsi: String,
    val kotkab: String,
    val kecamatan: String,
    val desa: String
)

data class DataWilayah(
    val lokasi: LokasiInfo,
    val cuaca: List<List<CuacaItem>>
)

data class CuacaItem(
    @SerializedName("local_datetime")
    val waktuLokal: String,

    @SerializedName("t")
    val suhu: Int,

    @SerializedName("hu")
    val kelembapan: Int,

    @SerializedName("weather_desc")
    val kondisiCuaca: String,

    @SerializedName("ws")
    val kecepatanAngin: Double,

    @SerializedName("wd")
    val arahAngin: String,

    @SerializedName("image")
    val iconUrl: String?
)