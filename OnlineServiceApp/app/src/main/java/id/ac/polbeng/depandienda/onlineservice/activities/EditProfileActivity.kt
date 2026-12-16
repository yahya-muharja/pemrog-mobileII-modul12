package id.ac.polbeng.depandienda.onlineservice.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import id.ac.polbeng.depandienda.onlineservice.data.LocalDemoStore
import id.ac.polbeng.depandienda.onlineservice.databinding.ActivityEditProfileBinding
import id.ac.polbeng.depandienda.onlineservice.helpers.Config
import id.ac.polbeng.depandienda.onlineservice.helpers.SessionHandler
import id.ac.polbeng.depandienda.onlineservice.models.DefaultResponse
import id.ac.polbeng.depandienda.onlineservice.services.ServiceBuilder
import id.ac.polbeng.depandienda.onlineservice.services.UserService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProfileBinding
    private val session by lazy { SessionHandler(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val user = session.getUser()
        binding.etNama.setText(user.nama)
        binding.etEmail.setText(user.email)
        binding.etTanggalLahir.setText(user.tanggalLahir)
        binding.etJenisKelamin.setText(user.jenisKelamin)
        binding.etNomorHP.setText(user.nomorHP)
        binding.etAlamat.setText(user.alamat)
        binding.btnUpdateProfile.setOnClickListener { updateProfile() }
    }

    private fun updateProfile() {
        val current = session.getUser()
        val updated = current.copy(
            nama = binding.etNama.text.toString().trim(),
            tanggalLahir = binding.etTanggalLahir.text.toString().trim(),
            jenisKelamin = binding.etJenisKelamin.text.toString().trim(),
            nomorHP = binding.etNomorHP.text.toString().trim(),
            alamat = binding.etAlamat.text.toString().trim()
        )
        binding.progressBar.visibility = View.VISIBLE
        if (Config.USE_LOCAL_DEMO) {
            val users = LocalDemoStore.users(this)
            val idx = users.indexOfFirst { it.id == updated.id }
            if (idx >= 0) users[idx] = updated
            LocalDemoStore.saveUsers(this, users)
            session.createLoginSession(updated)
            binding.progressBar.visibility = View.GONE
            Toast.makeText(this, "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        ServiceBuilder.buildService(UserService::class.java).updateUser(updated)
            .enqueue(object : Callback<DefaultResponse> {
                override fun onResponse(call: Call<DefaultResponse>, response: Response<DefaultResponse>) {
                    binding.progressBar.visibility = View.GONE
                    if (response.isSuccessful && response.body()?.error == false) {
                        session.createLoginSession(updated)
                        Toast.makeText(this@EditProfileActivity, "Profil diperbarui", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@EditProfileActivity, response.body()?.message ?: "Gagal memperbarui", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@EditProfileActivity, "Gagal terhubung: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
