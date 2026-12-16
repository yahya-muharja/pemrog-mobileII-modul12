package id.ac.polbeng.depandienda.onlineservice.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import id.ac.polbeng.depandienda.onlineservice.databinding.ItemJasaBinding
import id.ac.polbeng.depandienda.onlineservice.models.Jasa

class JasaAdapter(
    private var list: List<Jasa> = emptyList(),
    private val onClick: (Jasa) -> Unit
) : RecyclerView.Adapter<JasaAdapter.ViewHolder>() {

    fun submitList(newList: List<Jasa>) {
        list = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemJasaBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(jasa: Jasa) {
            binding.tvNamaJasa.text = jasa.namaJasa
            binding.tvNamaPenyedia.text = jasa.namaPenyedia
            binding.tvDeskripsi.text = jasa.deskripsiSingkat
            binding.tvRating.text = "Rating: ${jasa.rating}/5"
            binding.root.setOnClickListener { onClick(jasa) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemJasaBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(list[position])
    override fun getItemCount(): Int = list.size
}
