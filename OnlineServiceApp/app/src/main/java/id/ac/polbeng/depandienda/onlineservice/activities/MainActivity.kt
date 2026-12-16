package id.ac.polbeng.depandienda.onlineservice.activities

import android.os.Bundle
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import id.ac.polbeng.depandienda.onlineservice.R
import id.ac.polbeng.depandienda.onlineservice.databinding.ActivityMainBinding
import id.ac.polbeng.depandienda.onlineservice.fragments.HomeFragment
import id.ac.polbeng.depandienda.onlineservice.fragments.ProfileFragment
import id.ac.polbeng.depandienda.onlineservice.fragments.ServiceFragment
import id.ac.polbeng.depandienda.onlineservice.helpers.SessionHandler

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val toggle = ActionBarDrawerToggle(this, binding.drawerLayout, binding.toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close)
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        binding.toolbar.setNavigationOnClickListener {
            if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                binding.drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                binding.drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        // Header navigation drawer membaca sesi user yang sedang login.
        val header = binding.navView.getHeaderView(0)
        val user = SessionHandler(this).getUser()
        header.findViewById<android.widget.TextView>(R.id.tvHeaderName).text = user.nama ?: "Pengguna"
        header.findViewById<android.widget.TextView>(R.id.tvHeaderEmail).text = user.email ?: ""

        if (savedInstanceState == null) {
            replaceFragment(HomeFragment(), "Home")
        }

        binding.navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> replaceFragment(HomeFragment(), "Home")
                R.id.nav_service -> replaceFragment(ServiceFragment(), "Service")
                R.id.nav_profile -> replaceFragment(ProfileFragment(), "Profile")
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun replaceFragment(fragment: Fragment, title: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
        supportActionBar?.title = "Online Service App — $title"
    }

    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else super.onBackPressed()
    }
}
