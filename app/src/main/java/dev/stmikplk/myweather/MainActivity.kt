package dev.stmikplk.myweather

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var tvLokasi: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var cuacaAdapter: CuacaAdapter

    // Pemetaan Kecamatan di Kota Palangka Raya ke kode ADM4 BMKG
    private val daftarKecamatan = listOf(
        "Kec. Pahandut (Kel. Langkai)" to "62.71.01.1003",
        "Kec. Jekan Raya (Kel. Menteng)" to "62.71.03.1001",
        "Kec. Bukit Batu (Kel. Tangkiling)" to "62.71.02.1004",
        "Kec. Sabangau (Kel. Kereng Bangkirai)" to "62.71.04.1003",
        "Kec. Rakumpit (Kel. Petuk Barunai)" to "62.71.05.1001"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val spinnerKecamatan = findViewById<Spinner>(R.id.spinnerKecamatan)
        tvLokasi = findViewById(R.id.tvLokasi)
        progressBar = findViewById(R.id.progressBar)
        val rvCuaca = findViewById<RecyclerView>(R.id.rvCuaca)

        cuacaAdapter = CuacaAdapter()
        rvCuaca.layoutManager = LinearLayoutManager(this)
        rvCuaca.adapter = cuacaAdapter

        // Mengisi Spinner dengan nama kecamatan di Kota Palangka Raya
        val namaKecamatan = daftarKecamatan.map { it.first }
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            namaKecamatan
        )
        spinnerKecamatan.adapter = spinnerAdapter

        spinnerKecamatan.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val kodeAdm4Terpilih = daftarKecamatan[position].second
                ambilCuacaPalangkaRaya(kodeAdm4Terpilih)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // Mengecek ketersediaan internet sekaligus jenis antarmuka nirkabel yang aktif
    private fun cekJenisKoneksi(): String? {
        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return null
        val capabilities =
            connectivityManager.getNetworkCapabilities(network) ?: return null

        if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            return null
        }

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Data Seluler"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> null
        }
    }

    private fun ambilCuacaPalangkaRaya(kodeAdm4: String) {
        val jenisKoneksi = cekJenisKoneksi()

        // 1. Hentikan proses sebelum memanggil API jika perangkat sedang offline
        if (jenisKoneksi == null) {
            progressBar.visibility = View.GONE
            cuacaAdapter.updateData(emptyList()) // Kosongkan data kecamatan sebelumnya
            tvLokasi.text = "Tidak ada koneksi internet. Aktifkan Wi-Fi atau Data Seluler."
            return
        }

        progressBar.visibility = View.VISIBLE
        tvLokasi.text = "Mengambil data dari BMKG via $jenisKoneksi..."

        lifecycleScope.launch {
            try {
                val response = BmkgClient.instance.getPrakiraanCuaca(kodeAdm4)
                progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val info = body.lokasi
                    tvLokasi.text =
                        "Lokasi: Kel. ${info.desa}, Kec. ${info.kecamatan}, ${info.kotkab} ($jenisKoneksi)"

                    // Menggabungkan array cuaca 3 harian (List<List<CuacaItem>>) menjadi satu daftar
                    val daftarCuaca = body.data.firstOrNull()?.cuaca?.flatten() ?: emptyList()
                    cuacaAdapter.updateData(daftarCuaca)
                } else {
                    tvLokasi.text = "Gagal memuat data (HTTP ${response.code()})"
                }
            } catch (e: IOException) {
                // 2. Menangani kondisi jika jaringan tiba-tiba terputus saat proses request berjalan
                progressBar.visibility = View.GONE
                cuacaAdapter.updateData(emptyList())
                tvLokasi.text = "Koneksi terputus saat menghubungi server BMKG."
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                tvLokasi.text = "Terjadi kesalahan: ${e.localizedMessage}"
            }
        }
    }
}