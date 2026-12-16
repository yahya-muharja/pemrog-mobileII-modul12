package id.ac.polbeng.depandienda.onlineservice.models

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Jasa(
    @SerializedName("id") var idJasa: Int = 0,
    @SerializedName("nama_penyedia") var namaPenyedia: String? = null,
    @SerializedName("nomor_hp") var nomorHP: String? = null,
    @SerializedName("nama_jasa") var namaJasa: String? = null,
    @SerializedName("deskripsi_singkat") var deskripsiSingkat: String? = null,
    @SerializedName("uraian_deskripsi") var uraianDeskripsi: String? = null,
    @SerializedName("rating") var rating: Int = 0,
    @SerializedName("gambar") var gambar: String? = null
) : Serializable
