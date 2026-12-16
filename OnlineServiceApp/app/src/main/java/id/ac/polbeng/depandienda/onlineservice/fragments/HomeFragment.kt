package id.ac.polbeng.depandienda.onlineservice.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import id.ac.polbeng.depandienda.onlineservice.activities.DetailJasaActivity
import id.ac.polbeng.depandienda.onlineservice.adapters.JasaAdapter
import id.ac.polbeng.depandienda.onlineservice.data.LocalDemoStore
import id.ac.polbeng.depandienda.onlineservice.databinding.FragmentHomeBinding
import id.ac.polbeng.depandienda.onlineservice.helpers.Config
import id.ac.polbeng.depandienda.onlineservice.helpers.SessionHandler
import id.ac.polbeng.depandienda.onlineservice.viewmodel.HomeViewModel

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        val homeViewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        homeViewModel.text.observe(viewLifecycleOwner) { binding.tvHomeInfo.text = it }

        val user = SessionHandler(requireContext()).getUser()
        binding.tvWelcome.text = "Selamat datang, ${user.nama ?: "Pengguna"}!"
        binding.tvEmail.text = user.email ?: ""

        val adapter = JasaAdapter { jasa ->
            val intent = Intent(requireContext(), DetailJasaActivity::class.java)
            intent.putExtra(Config.EXTRA_JASA, jasa)
            startActivity(intent)
        }
        binding.rvJasaHome.layoutManager = LinearLayoutManager(requireContext())
        binding.rvJasaHome.adapter = adapter
        adapter.submitList(LocalDemoStore.jasa(requireContext()))
        return binding.root
    }
}
