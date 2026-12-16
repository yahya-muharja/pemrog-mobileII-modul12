package id.ac.polbeng.depandienda.onlineservice.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import id.ac.polbeng.depandienda.onlineservice.activities.EditProfileActivity
import id.ac.polbeng.depandienda.onlineservice.activities.LoginActivity
import id.ac.polbeng.depandienda.onlineservice.data.LocalDemoStore
import id.ac.polbeng.depandienda.onlineservice.databinding.FragmentProfileBinding
import id.ac.polbeng.depandienda.onlineservice.helpers.Config
import id.ac.polbeng.depandienda.onlineservice.helpers.SessionHandler
import id.ac.polbeng.depandienda.onlineservice.models.DefaultResponse
import id.ac.polbeng.depandienda.onlineservice.services.ServiceBuilder
import id.ac.polbeng.depandienda.onlineservice.services.UserService
import id.ac.polbeng.depandienda.onlineservice.viewmodel.ProfileViewModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        val viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]
        viewModel.text.observe(viewLifecycleOwner) { binding.tvProfileInfo.text = it }
        loadProfile()

        binding.btnEditProfile.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }
        binding.btnDeleteAccount.setOnClickListener { confirmDeleteAccount() }
        binding.btnLogout.setOnClickListener { logout() }
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        loadProfile()
    }

    private fun loadProfile() {
        val user = SessionHandler(requireContext()).getUser()
        binding.tvNama.text = user.nama ?: "-"
        binding.tvEmail.text = user.email ?: "-"
        binding.tvTanggalLahir.text = user.tanggalLahir ?: "-"
        binding.tvJenisKelamin.text = user.jenisKelamin ?: "-"
        binding.tvNomorHP.text = user.nomorHP ?: "-"
        binding.tvAlamat.text = user.alamat ?: "-"
    }

    private fun confirmDeleteAccount() {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Akun")
            .setMessage("Akun yang dihapus tidak dapat dikembalikan. Lanjutkan?")
            .setPositiveButton("Hapus") { _, _ -> deleteAccount() }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteAccount() {
        val user = SessionHandler(requireContext()).getUser()
        if (Config.USE_LOCAL_DEMO) {
            val users = LocalDemoStore.users(requireContext())
            users.removeAll { it.id == user.id }
            LocalDemoStore.saveUsers(requireContext(), users)
            Toast.makeText(requireContext(), "Akun berhasil dihapus", Toast.LENGTH_SHORT).show()
            logout()
            return
        }
        ServiceBuilder.buildService(UserService::class.java).deleteUser(user.id)
            .enqueue(object : Callback<DefaultResponse> {
                override fun onResponse(call: Call<DefaultResponse>, response: Response<DefaultResponse>) {
                    if (response.isSuccessful && response.body()?.error == false) logout()
                    else Toast.makeText(requireContext(), response.body()?.message ?: "Gagal menghapus akun", Toast.LENGTH_SHORT).show()
                }
                override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                    Toast.makeText(requireContext(), "Gagal terhubung: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun logout() {
        SessionHandler(requireContext()).logoutUser()
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
