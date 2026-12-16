package id.ac.polbeng.depandienda.onlineservice.activities

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import id.ac.polbeng.depandienda.onlineservice.data.LocalDemoStore
import id.ac.polbeng.depandienda.onlineservice.databinding.ActivityAddJasaBinding
import id.ac.polbeng.depandienda.onlineservice.helpers.Config
import id.ac.polbeng.depandienda.onlineservice.helpers.SessionHandler
import id.ac.polbeng.depandienda.onlineservice.models.Jasa
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import id.ac.polbeng.depandienda.onlineservice.services.ServiceBuilder
import id.ac.polbeng.depandienda.onlineservice.services.JasaService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import id.ac.polbeng.depandienda.onlineservice.models.DefaultResponse

class AddJasaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddJasaBinding
    private var selectedImageUri: Uri? = null
    private var editingJasa: Jasa? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            binding.tvImageUri.text = "Gambar terpilih: $uri"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddJasaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editingJasa = intent.getSerializableExtra(Config.EXTRA_JASA) as? Jasa
        val user = SessionHandler(this).getUser()
        if (editingJasa != null) {
            val j = editingJasa!!
            binding.tvTitle.text = "Edit Jasa"
            binding.etNamaPenyedia.setText(j.namaPenyedia)
            binding.etNomorHP.setText(j.nomorHP)
            binding.etNamaJasa.setText(j.namaJasa)
            binding.etDeskripsiSingkat.setText(j.deskripsiSingkat)
            binding.etUraian.setText(j.uraianDeskripsi)
            binding.etRating.setText(j.rating.toString())
            if (!j.gambar.isNullOrEmpty()) binding.tvImageUri.text = "Gambar: ${j.gambar}"
        } else {
            binding.etNamaPenyedia.setText(user.nama)
            binding.etNomorHP.setText(user.nomorHP)
        }

        binding.btnPickImage.setOnClickListener { pickImage.launch("image/*") }
        binding.btnSimpanJasa.setOnClickListener { saveJasa() }
    }

    private fun part(text: String) = text.toRequestBody("text/plain".toMediaTypeOrNull())

    private fun saveJasa() {
        val namaJasa = binding.etNamaJasa.text.toString().trim()
        val deskripsiSingkat = binding.etDeskripsiSingkat.text.toString().trim()
        val uraian = binding.etUraian.text.toString().trim()
        val rating = binding.etRating.text.toString().toIntOrNull() ?: 0
        if (namaJasa.isEmpty() || deskripsiSingkat.isEmpty()) {
            Toast.makeText(this, "Nama jasa dan deskripsi singkat wajib diisi", Toast.LENGTH_SHORT).show(); return
        }
        val jasa = Jasa(
            idJasa = editingJasa?.idJasa ?: 0,
            namaPenyedia = binding.etNamaPenyedia.text.toString().trim(),
            nomorHP = binding.etNomorHP.text.toString().trim(),
            namaJasa = namaJasa,
            deskripsiSingkat = deskripsiSingkat,
            uraianDeskripsi = uraian,
            rating = rating,
            gambar = selectedImageUri?.toString() ?: editingJasa?.gambar ?: ""
        )
        binding.progressBar.visibility = View.VISIBLE
        if (Config.USE_LOCAL_DEMO) {
            val list = LocalDemoStore.jasa(this)
            if (editingJasa == null) {
                jasa.idJasa = (list.maxOfOrNull { it.idJasa } ?: 0) + 1
                list.add(jasa)
            } else {
                val idx = list.indexOfFirst { it.idJasa == jasa.idJasa }
                if (idx >= 0) list[idx] = jasa
            }
            LocalDemoStore.saveJasa(this, list)
            binding.progressBar.visibility = View.GONE
            Toast.makeText(this, "Jasa berhasil disimpan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val userId = SessionHandler(this).getUser().id
        val imagePart: MultipartBody.Part? = null // mode API: kirim file gambar hasil picker bila server aktif
        ServiceBuilder.buildService(JasaService::class.java).addJasa(
            imagePart,
            part(userId.toString()),
            part(namaJasa),
            part(deskripsiSingkat),
            part(uraian),
            part(rating.toString()),
            part(jasa.gambar ?: "")
        ).enqueue(object : Callback<DefaultResponse> {
            override fun onResponse(call: Call<DefaultResponse>, response: Response<DefaultResponse>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body()?.error == false) {
                    Toast.makeText(this@AddJasaActivity, "Jasa berhasil disimpan", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@AddJasaActivity, response.body()?.message ?: "Gagal menyimpan jasa", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@AddJasaActivity, "Gagal terhubung: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
