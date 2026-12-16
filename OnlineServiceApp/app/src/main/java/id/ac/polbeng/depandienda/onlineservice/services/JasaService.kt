package id.ac.polbeng.depandienda.onlineservice.services

import id.ac.polbeng.depandienda.onlineservice.models.DefaultResponse
import id.ac.polbeng.depandienda.onlineservice.models.JasaResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Part

interface JasaService {
    @GET("services")
    fun getJasa(): Call<JasaResponse>

    @GET("services/{id}")
    fun getJasaById(
        @Path("id") id: Int
    ): Call<JasaResponse>

    @Multipart
    @POST("services")
    fun addJasa(
        @Part image: MultipartBody.Part?,
        @Part("id_user") idUser: RequestBody,
        @Part("nama_jasa") namaJasa: RequestBody,
        @Part("deskripsi_singkat") deskripsiSingkat: RequestBody,
        @Part("uraian_deskripsi") uraianDeskripsi: RequestBody,
        @Part("rating") rating: RequestBody,
        @Part("file") gambar: RequestBody
    ): Call<DefaultResponse>

    @DELETE("services/{id}")
    fun deleteJasa(
        @Path("id") id: Int
    ): Call<DefaultResponse>
}
