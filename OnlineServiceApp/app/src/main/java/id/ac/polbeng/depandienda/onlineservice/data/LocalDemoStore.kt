package id.ac.polbeng.depandienda.onlineservice.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import id.ac.polbeng.depandienda.onlineservice.models.Jasa
import id.ac.polbeng.depandienda.onlineservice.models.User

/**
 * Penyimpanan demo lokal (SharedPreferences + Gson) yang meniru kontrak
 * endpoint REST API modul: register, login, dan daftar jasa.
 * Dipakai hanya selama Config.USE_LOCAL_DEMO = true.
 */
object LocalDemoStore {
    private const val PREF = "online_service_demo_store"
    private const val KEY_USERS = "users"
    private const val KEY_JASA = "jasa"
    private val gson = Gson()

    fun users(context: Context): MutableList<User> {
        val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_USERS, null)
        if (json != null) {
            val type = object : TypeToken<MutableList<User>>() {}.type
            return gson.fromJson(json, type)
        }
        val seed = mutableListOf(
            User(
                id = 1, nama = "Depandi Enda", tanggalLahir = "22 Mei 1990",
                jenisKelamin = "Pria", nomorHP = "0852-7447-2585",
                alamat = "Kompleks Sartika No. 6B, Jl. Bantan, Bengkalis - Riau",
                email = "depandienda@gmail.com", password = "123456", gambar = ""
            ),
            User(
                id = 2, nama = "Yahya Muharja", tanggalLahir = "1 Januari 2004",
                jenisKelamin = "Pria", nomorHP = "0812-3456-7890",
                alamat = "Bengkalis, Riau",
                email = "yahya@students.polbeng.ac.id", password = "123456", gambar = ""
            )
        )
        saveUsers(context, seed)
        return seed
    }

    fun saveUsers(context: Context, users: List<User>) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putString(KEY_USERS, gson.toJson(users)).apply()
    }

    fun jasa(context: Context): MutableList<Jasa> {
        val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_JASA, null)
        if (json != null) {
            val type = object : TypeToken<MutableList<Jasa>>() {}.type
            return gson.fromJson(json, type)
        }
        val seed = mutableListOf(
            Jasa(1, "Studio Kreatif Bengkalis", "0852-1111-2222", "Jasa Desain Logo",
                "Logo profesional untuk UMKM dan komunitas.",
                "Pembuatan logo dengan 3 alternatif konsep, revisi 2 kali, file sumber AI/PNG/JPG.",
                5, ""),
            Jasa(2, "Depandi Enda", "0852-7447-2585", "Jasa Pembuatan Website",
                "Website profil dan landing page responsif.",
                "Website company profile dengan halaman beranda, layanan, galeri, dan kontak.",
                5, ""),
            Jasa(3, "Bengkel Maju Motor", "0813-9876-5432", "Servis AC Mobil",
                "Servis dan isi freon AC mobil bergaransi.",
                "Pengecekan tekanan freon, pembersihan evaporator, dan garansi pekerjaan 30 hari.",
                4, "")
        )
        saveJasa(context, seed)
        return seed
    }

    fun saveJasa(context: Context, list: List<Jasa>) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putString(KEY_JASA, gson.toJson(list)).apply()
    }
}
