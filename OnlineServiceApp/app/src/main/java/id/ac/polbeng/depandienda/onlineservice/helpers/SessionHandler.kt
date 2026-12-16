package id.ac.polbeng.depandienda.onlineservice.helpers

import android.content.Context
import android.content.SharedPreferences
import id.ac.polbeng.depandienda.onlineservice.models.User

class SessionHandler(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun createLoginSession(user: User) {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putInt(KEY_ID, user.id)
            .putString(KEY_NAMA, user.nama)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_TANGGAL_LAHIR, user.tanggalLahir)
            .putString(KEY_JENIS_KELAMIN, user.jenisKelamin)
            .putString(KEY_NOMOR_HP, user.nomorHP)
            .putString(KEY_ALAMAT, user.alamat)
            .putString(KEY_GAMBAR, user.gambar)
            .apply()
    }

    fun getUser(): User = User(
        id = prefs.getInt(KEY_ID, 0),
        nama = prefs.getString(KEY_NAMA, null),
        email = prefs.getString(KEY_EMAIL, null),
        tanggalLahir = prefs.getString(KEY_TANGGAL_LAHIR, null),
        jenisKelamin = prefs.getString(KEY_JENIS_KELAMIN, null),
        nomorHP = prefs.getString(KEY_NOMOR_HP, null),
        alamat = prefs.getString(KEY_ALAMAT, null),
        gambar = prefs.getString(KEY_GAMBAR, null)
    )

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_LOGGED_IN, false)

    fun logoutUser() { prefs.edit().clear().apply() }

    companion object {
        private const val PREF_NAME = "OnlineServiceSession"
        private const val KEY_LOGGED_IN = "isLoggedIn"
        private const val KEY_ID = "id"
        private const val KEY_NAMA = "nama"
        private const val KEY_EMAIL = "email"
        private const val KEY_TANGGAL_LAHIR = "tanggal_lahir"
        private const val KEY_JENIS_KELAMIN = "jenis_kelamin"
        private const val KEY_NOMOR_HP = "nomor_hp"
        private const val KEY_ALAMAT = "alamat"
        private const val KEY_GAMBAR = "gambar"
    }
}
