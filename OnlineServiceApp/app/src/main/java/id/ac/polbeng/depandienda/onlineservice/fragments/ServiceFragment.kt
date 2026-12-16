package id.ac.polbeng.depandienda.onlineservice.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import id.ac.polbeng.depandienda.onlineservice.activities.AddJasaActivity
import id.ac.polbeng.depandienda.onlineservice.activities.DetailJasaActivity
import id.ac.polbeng.depandienda.onlineservice.adapters.JasaAdapter
import id.ac.polbeng.depandienda.onlineservice.data.LocalDemoStore
import id.ac.polbeng.depandienda.onlineservice.databinding.FragmentServiceBinding
import id.ac.polbeng.depandienda.onlineservice.helpers.Config
import id.ac.polbeng.depandienda.onlineservice.viewmodel.UserServiceViewModel

class ServiceFragment : Fragment() {
    private lateinit var binding: FragmentServiceBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentServiceBinding.inflate(inflater, container, false)
        val viewModel = ViewModelProvider(this)[UserServiceViewModel::class.java]
        viewModel.text.observe(viewLifecycleOwner) { binding.tvServiceInfo.text = it }

        val adapter = JasaAdapter { jasa ->
            val intent = Intent(requireContext(), DetailJasaActivity::class.java)
            intent.putExtra(Config.EXTRA_JASA, jasa)
            startActivity(intent)
        }
        binding.rvJasa.layoutManager = LinearLayoutManager(requireContext())
        binding.rvJasa.adapter = adapter
        adapter.submitList(LocalDemoStore.jasa(requireContext()))

        binding.btnAddJasa.setOnClickListener {
            startActivity(Intent(requireContext(), AddJasaActivity::class.java))
        }
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        (binding.rvJasa.adapter as? JasaAdapter)?.submitList(LocalDemoStore.jasa(requireContext()))
    }
}
