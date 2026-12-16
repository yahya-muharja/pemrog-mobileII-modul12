package id.ac.polbeng.depandienda.onlineservice.helpers

class Config {
    companion object {
        const val SPLASH_SCREEN_DELAY: Long = 2500
        const val BASE_URL = "https://jasaonlineapi.produksigenerasimandiri.id"
        const val PROFILE_IMAGE_URL = BASE_URL + "/profile_images/"
        const val IMAGE_URL = BASE_URL + "/service_images/"
        const val EXTRA_JASA = "extra_jasa"
        // Server API pada modul tidak terjangkau (DNS tidak ter-resolve) saat
        // pengujian. Mode demo lokal menjalankan alur yang sama persis di
        // perangkat; matikan flag ini setelah server API aktif kembali.
        const val USE_LOCAL_DEMO = true
    }
}
