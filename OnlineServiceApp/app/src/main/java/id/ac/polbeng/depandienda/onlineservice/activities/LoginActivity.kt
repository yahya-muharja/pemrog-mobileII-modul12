package id.ac.polbeng.depandienda.onlineservice.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import id.ac.polbeng.depandienda.onlineservice.data.LocalDemoStore
import id.ac.polbeng.depandienda.onlineservice.databinding.ActivityLoginBinding
import id.ac.polbeng.depandienda.onlineservice.helpers.Config
import id.ac.polbeng.depandienda.onlineservice.helpers.SessionHandler
import id.ac.polbeng.depandienda.onlineservice.models.LoginResponse
import id.ac.polbeng.depandienda.onlineservice.services.ServiceBuilder
import id.ac.polbeng.depandienda.onlineservice.services.UserService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (SessionHandler(this).isLoggedIn()) {
            startActivity(Intent(this, MainActivity::class.java)); finish(); return
        }
        binding.tvDemoInfo.text = if (Config.USE_LOCAL_DEMO) {
            "Mode demo lokal aktif (server API modul tidak terjangkau).\n" +
                "Akun demo: depandienda@gmail.com / 123456"
        } else "Mode API online: ${Config.BASE_URL}"

        binding.btnLogin.setOnClickListener { login() }
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show(); return
        }
        binding.progressBar.visibility = View.VISIBLE
        if (Config.USE_LOCAL_DEMO) {
            val user = LocalDemoStore.users(this).firstOrNull { it.email == email && it.password == password }
            binding.progressBar.visibility = View.GONE
            if (user != null) onLoginSuccess(user) else {
                Toast.makeText(this, "Login gagal: email/password tidak cocok", Toast.LENGTH_SHORT).show()
            }
            return
        }
        val filter = HashMap<String, String>()
        filter["email"] = email
        filter["password"] = password
        val service = ServiceBuilder.buildService(UserService::class.java)
        service.loginUser(filter).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                binding.progressBar.visibility = View.GONE
                val body = response.body()
                if (response.isSuccessful && body?.error == false && body.user != null) {
                    onLoginSuccess(body.user)
                } else {
                    Toast.makeText(this@LoginActivity, body?.message ?: "Login gagal", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@LoginActivity, "Gagal terhubung: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun onLoginSuccess(user: id.ac.polbeng.depandienda.onlineservice.models.User) {
        SessionHandler(this).createLoginSession(user)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
