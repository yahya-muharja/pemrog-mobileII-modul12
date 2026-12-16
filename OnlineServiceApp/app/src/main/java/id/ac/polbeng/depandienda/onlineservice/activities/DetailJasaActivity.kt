package id.ac.polbeng.depandienda.onlineservice.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import id.ac.polbeng.depandienda.onlineservice.data.LocalDemoStore
import id.ac.polbeng.depandienda.onlineservice.databinding.ActivityDetailJasaBinding
import id.ac.polbeng.depandienda.onlineservice.helpers.Config
import id.ac.polbeng.depandienda.onlineservice.models.DefaultResponse
import id.ac.polbeng.depandienda.onlineservice.models.Jasa
import id.ac.polbeng.depandienda.onlineservice.services.JasaService
import id.ac.polbeng.depandienda.onlineservice.services.ServiceBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DetailJasaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailJasaBinding
    private lateinit var jasa: Jasa

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailJasaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        jasa = intent.getSerializableExtra(Config.EXTRA_JASA) as? Jasa ?: return finish()

        binding.tvNamaJasa.text = jasa.namaJasa
        binding.tvNamaPenyedia.text = "Penyedia: ${jasa.namaPenyedia}"
        binding.tvNomorHP.text = "HP: ${jasa.nomorHP}"
        binding.tvDeskripsiSingkat.text = jasa.deskripsiSingkat
        binding.tvUraian.text = jasa.uraianDeskripsi
        binding.tvRating.text = "Rating: ${jasa.rating}/5"

        binding.btnEditJasa.setOnClickListener {
            val intent = Intent(this, AddJasaActivity::class.java)
            intent.putExtra(Config.EXTRA_JASA, jasa)
            startActivity(intent)
        }
        binding.btnDeleteJasa.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus Jasa")
                .setMessage("Jasa ${jasa.namaJasa} akan dihapus. Lanjutkan?")
                .setPositiveButton("Hapus") { _, _ -> deleteJasa() }
                .setNegativeButton("Batal", null)
                .show()
        }
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun deleteJasa() {
        if (Config.USE_LOCAL_DEMO) {
            val list = LocalDemoStore.jasa(this)
            list.removeAll { it.idJasa == jasa.idJasa }
            LocalDemoStore.saveJasa(this, list)
            Toast.makeText(this, "Jasa berhasil dihapus", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        ServiceBuilder.buildService(JasaService::class.java).deleteJasa(jasa.idJasa)
            .enqueue(object : Callback<DefaultResponse> {
                override fun onResponse(call: Call<DefaultResponse>, response: Response<DefaultResponse>) {
                    if (response.isSuccessful && response.body()?.error == false) {
                        Toast.makeText(this@DetailJasaActivity, "Jasa dihapus", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@DetailJasaActivity, response.body()?.message ?: "Gagal menghapus", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                    Toast.makeText(this@DetailJasaActivity, "Gagal terhubung: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
