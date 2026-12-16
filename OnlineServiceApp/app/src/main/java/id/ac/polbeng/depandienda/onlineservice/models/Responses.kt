package id.ac.polbeng.depandienda.onlineservice.models

import com.google.gson.annotations.SerializedName

data class DefaultResponse(
    @SerializedName("error") val error: Boolean = false,
    @SerializedName("message") val message: String? = null
)

data class LoginResponse(
    @SerializedName("error") val error: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("user") val user: User? = null
)

data class JasaResponse(
    @SerializedName("error") val error: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("services") val jasa: List<Jasa>? = null
)
