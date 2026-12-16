package id.ac.polbeng.depandienda.onlineservice.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import id.ac.polbeng.depandienda.onlineservice.databinding.ActivitySplashBinding
import id.ac.polbeng.depandienda.onlineservice.helpers.Config
import id.ac.polbeng.depandienda.onlineservice.helpers.SessionHandler

class SplashScreenActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Handler(Looper.getMainLooper()).postDelayed({
            val session = SessionHandler(this)
            val intent = if (session.isLoggedIn()) {
                Intent(this, MainActivity::class.java)
            } else {
                Intent(this, LoginActivity::class.java)
            }
            startActivity(intent)
            finish()
        }, Config.SPLASH_SCREEN_DELAY)
    }
}
