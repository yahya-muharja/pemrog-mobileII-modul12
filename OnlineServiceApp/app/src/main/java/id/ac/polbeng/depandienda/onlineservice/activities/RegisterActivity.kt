package id.ac.polbeng.depandienda.onlineservice.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import id.ac.polbeng.depandienda.onlineservice.data.LocalDemoStore
import id.ac.polbeng.depandienda.onlineservice.databinding.ActivityRegisterBinding
import id.ac.polbeng.depandienda.onlineservice.helpers.Config
import id.ac.polbeng.depandienda.onlineservice.models.DefaultResponse
import id.ac.polbeng.depandienda.onlineservice.models.User
import id.ac.polbeng.depandienda.onlineservice.services.ServiceBuilder
import id.ac.polbeng.depandienda.onlineservice.services.UserService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnSubmit.setOnClickListener { register() }
    }

    private fun register() {
        val nama = binding.etNama.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        if (nama.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Nama, email, dan password wajib diisi", Toast.LENGTH_SHORT).show(); return
        }
        val newUser = User(
            nama = nama,
            email = email,
            password = password,
            tanggalLahir = binding.etTanggalLahir.text.toString().trim(),
            jenisKelamin = binding.etJenisKelamin.text.toString().trim(),
            nomorHP = binding.etNomorHP.text.toString().trim(),
            alamat = binding.etAlamat.text.toString().trim(),
            gambar = ""
        )
        binding.progressBar.visibility = View.VISIBLE
        if (Config.USE_LOCAL_DEMO) {
            val users = LocalDemoStore.users(this)
            binding.progressBar.visibility = View.GONE
            if (users.any { it.email == email }) {
                Toast.makeText(this, "Email sudah terdaftar", Toast.LENGTH_SHORT).show(); return
            }
            newUser.id = (users.maxOfOrNull { it.id } ?: 0) + 1
            users.add(newUser)
            LocalDemoStore.saveUsers(this, users)
            Toast.makeText(this, "Registrasi berhasil, silakan login", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val service = ServiceBuilder.buildService(UserService::class.java)
        service.registerUser(newUser).enqueue(object : Callback<DefaultResponse> {
            override fun onResponse(call: Call<DefaultResponse>, response: Response<DefaultResponse>) {
                binding.progressBar.visibility = View.GONE
                val body = response.body()
                if (response.isSuccessful && body?.error == false) {
                    Toast.makeText(this@RegisterActivity, "Registrasi berhasil", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@RegisterActivity, body?.message ?: "Registrasi gagal", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@RegisterActivity, "Gagal terhubung: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
