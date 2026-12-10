package dev.stmikplk.myweather

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.decode.SvgDecoder
import coil.load

class CuacaAdapter(private var listCuaca: List<CuacaItem> = emptyList()) :
    RecyclerView.Adapter<CuacaAdapter.CuacaViewHolder>() {

    class CuacaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvWaktu: TextView = view.findViewById(R.id.tvWaktu)
        val tvSuhu: TextView = view.findViewById(R.id.tvSuhu)
        val ivIconCuaca: ImageView = view.findViewById(R.id.ivIconCuaca)
        val tvKondisi: TextView = view.findViewById(R.id.tvKondisi)
        val tvDetail: TextView = view.findViewById(R.id.tvDetail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CuacaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cuaca, parent, false)
        return CuacaViewHolder(view)
    }

    override fun onBindViewHolder(holder: CuacaViewHolder, position: Int) {
        val item = listCuaca[position]
        holder.tvWaktu.text = "${item.waktuLokal} WIB"
        holder.tvSuhu.text = "${item.suhu}°C"
        holder.tvKondisi.text = item.kondisiCuaca
        holder.tvDetail.text =
            "Kelembapan: ${item.kelembapan}% | Angin: ${item.kecepatanAngin} km/j (${item.arahAngin})"

        // Memuat ikon cuaca berformat SVG dari properti "image" JSON BMKG
        holder.ivIconCuaca.load(item.iconUrl) {
            decoderFactory(SvgDecoder.Factory())
            crossfade(true)
            placeholder(android.R.drawable.ic_menu_recent_history)
            error(android.R.drawable.ic_dialog_alert)
        }
    }

    override fun getItemCount(): Int = listCuaca.size

    fun updateData(newList: List<CuacaItem>) {
        listCuaca = newList
        notifyDataSetChanged()
    }
}