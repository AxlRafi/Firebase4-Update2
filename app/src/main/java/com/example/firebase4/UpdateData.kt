package com.example.firebase4

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.firebase4.databinding.ActivityUpdateDataBinding // Assuming this is your binding class location
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class UpdateData : AppCompatActivity() {

    //Deklarasi Variable
    private lateinit var binding: ActivityUpdateDataBinding
    private var database: DatabaseReference? = null
    private var auth: FirebaseAuth? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUpdateDataBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Update Data" // Use safe call to avoid crash if no action bar

        // Mendapatkan Instance autentikasi dan Referensi dari Database
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        displayInitialData() // Memanggil method untuk menampilkan data awal

        binding.update.setOnClickListener {
            // Mendapatkan Data Mahasiswa yang akan diupdate
            val cekNIM = binding.newNim.text.toString()
            val cekNama = binding.newNama.text.toString()
            val cekJurusan = binding.newJurusan.text.toString()
            val cekJenisKelamin = binding.newJenisKelamin.text.toString() // DITAMBAHKAN
            val cekAlamat = binding.newAlamat.text.toString() // DITAMBAHKAN

            // Mengecek agar tidak ada data yang kosong, saat proses update
            if (cekNIM.isEmpty() || cekNama.isEmpty() || cekJurusan.isEmpty() ||
                cekJenisKelamin.isEmpty() || cekAlamat.isEmpty()) { // DITAMBAHKAN
                Toast.makeText(
                    this@UpdateData,
                    "Data tidak boleh ada yang kosong",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                /*
                Menjalankan proses update data.
                Method Setter digunakan untuk mendapatkan data baru yang diinputkan User.
                */
                // DITAMBAHKAN (Konstruktor di-update)
                val mahasiswaBaru = data_mahasiswa(cekNIM, cekNama, cekJurusan, cekJenisKelamin, cekAlamat)
                updateMahasiswa(mahasiswaBaru)
            }
        }
    }

    // Menampilkan data yang akan di update
    private fun displayInitialData() {
        // Menampilkan data dari item yang dipilih sebelumnya
        val getNIM = intent.getStringExtra("dataNIM")
        val getNama = intent.getStringExtra("dataNama")
        val getJurusan = intent.getStringExtra("dataJurusan")
        val getJenisKelamin = intent.getStringExtra("dataJenisKelamin") // DITAMBAHKAN
        val getAlamat = intent.getStringExtra("dataAlamat") // DITAMBAHKAN

        binding.newNim.setText(getNIM)
        binding.newNama.setText(getNama)
        binding.newJurusan.setText(getJurusan)
        binding.newJenisKelamin.setText(getJenisKelamin) // DITAMBAHKAN
        binding.newAlamat.setText(getAlamat) // DITAMBAHKAN
    }

    // Proses Update data yang sudah ditentukan
    private fun updateMahasiswa(mahasiswa: data_mahasiswa) {
        val userID = auth?.uid
        val getKey = intent.getStringExtra("getPrimaryKey")

        // Ensure userID and getKey are not null before proceeding
        if (userID != null && getKey != null) {
            database?.child("Admin")
                ?.child(userID)
                ?.child("Mahasiswa")
                ?.child(getKey)
                ?.setValue(mahasiswa)
                ?.addOnSuccessListener {
                    binding.newNim.setText("")
                    binding.newNama.setText("")
                    binding.newJurusan.setText("")
                    binding.newJenisKelamin.setText("") // DITAMBAHKAN
                    binding.newAlamat.setText("") // DITAMBAHKAN
                    Toast.makeText(this@UpdateData, "Data Berhasil diubah", Toast.LENGTH_SHORT).show()
                    finish()
                }?.addOnFailureListener {
                    // It's good practice to handle failures too
                    Toast.makeText(this@UpdateData, "Gagal mengubah data", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "Error: User ID atau Primary Key tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }
}