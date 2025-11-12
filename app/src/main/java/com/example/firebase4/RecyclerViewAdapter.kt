package com.example.firebase4

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView

class RecyclerViewAdapter(
    private val listMahasiswa: ArrayList<data_mahasiswa>,
    private val context: Context,
    private val listener: dataListener
) : RecyclerView.Adapter<RecyclerViewAdapter.ViewHolder>() {

    interface dataListener {
        fun onDeleteData(data: data_mahasiswa?, position: Int)
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nimText: TextView = itemView.findViewById(R.id.nimx)
        val namaText: TextView = itemView.findViewById(R.id.namax)
        val jurusanText: TextView = itemView.findViewById(R.id.jurusanx)
        val jenisKelaminText: TextView = itemView.findViewById(R.id.jenis_kelaminx) // DITAMBAHKAN
        val alamatText: TextView = itemView.findViewById(R.id.alamatx) // DITAMBAHKAN
        val listItem: LinearLayout = itemView.findViewById(R.id.list_item)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.view_design, parent, false)
        return ViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val mahasiswa = listMahasiswa[position]
        holder.nimText.text = "NIM: ${mahasiswa.nim}"
        holder.namaText.text = "Nama: ${mahasiswa.nama}"
        holder.jurusanText.text = "Jurusan: ${mahasiswa.jurusan}"
        holder.jenisKelaminText.text = "Jenis Kelamin: ${mahasiswa.jenisKelamin}" // DITAMBAHKAN
        holder.alamatText.text = "Alamat: ${mahasiswa.alamat}" // DITAMBAHKAN

        // Listener dikembalikan menjadi setOnLongClickListener
        holder.listItem.setOnLongClickListener { view ->
            val action = arrayOf("Update", "Delete")
            val alert: AlertDialog.Builder = AlertDialog.Builder(view.context)
            alert.setItems(action) { _, i ->
                when (i) {
                    0 -> {
                        val bundle = Bundle()
                        bundle.putString("dataNIM", listMahasiswa[position].nim)
                        bundle.putString("dataNama", listMahasiswa[position].nama)
                        bundle.putString("dataJurusan", listMahasiswa[position].jurusan)
                        bundle.putString("dataJenisKelamin", listMahasiswa[position].jenisKelamin) // DITAMBAHKAN
                        bundle.putString("dataAlamat", listMahasiswa[position].alamat) // DITAMBAHKAN
                        bundle.putString("getPrimaryKey", listMahasiswa[position].key)
                        val intent = Intent(view.context, UpdateData::class.java)
                        intent.putExtras(bundle)
                        context.startActivity(intent)
                    }
                    1 -> {
                        listener.onDeleteData(mahasiswa, position)
                    }
                }
            }
            alert.create()
            alert.show()
            true
        }
    }

    override fun getItemCount(): Int = listMahasiswa.size
}