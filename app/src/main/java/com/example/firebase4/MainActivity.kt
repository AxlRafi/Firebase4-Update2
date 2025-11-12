package com.example.firebase4

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.firebase4.databinding.ActivityMainBinding
import com.firebase.ui.auth.AuthUI
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity(), View.OnClickListener {

    private var auth: FirebaseAuth? = null
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi tombol
        binding.logout.setOnClickListener(this)
        binding.save.setOnClickListener(this)
        binding.showdata.setOnClickListener(this)

        // Inisialisasi Firebase Auth
        auth = FirebaseAuth.getInstance()
    }

    private fun isEmpty(s: String): Boolean {
        return TextUtils.isEmpty(s)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {

            R.id.save -> {
                // Ambil user ID dari pengguna yang login
                val getUserID = auth?.currentUser?.uid

                if (getUserID == null) {
                    Toast.makeText(this, "User belum login!", Toast.LENGTH_SHORT).show()
                    return
                }

                // Ambil data dari input
                val getNIM = binding.nim.text.toString().trim()
                val getNama = binding.nama.text.toString().trim()
                val getJurusan = binding.jurusan.text.toString().trim()
                val getJenisKelamin = binding.jenisKelamin.text.toString().trim() // DITAMBAHKAN
                val getAlamat = binding.alamat.text.toString().trim() // DITAMBAHKAN

                // Cek kalau ada data kosong
                if (isEmpty(getNIM) || isEmpty(getNama) || isEmpty(getJurusan) ||
                    isEmpty(getJenisKelamin) || isEmpty(getAlamat)) { // DITAMBAHKAN
                    Toast.makeText(this, "Data tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    return
                }

                // Simpan ke Firebase
                val database = FirebaseDatabase.getInstance()
                val getReference: DatabaseReference = database.reference

                // DITAMBAHKAN (Konstruktor di-update)
                val mahasiswa = data_mahasiswa(getNIM, getNama, getJurusan, getJenisKelamin, getAlamat)

                getReference.child("Admin").child(getUserID).child("Mahasiswa").push()
                    .setValue(mahasiswa)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            binding.nim.setText("")
                            binding.nama.setText("")
                            binding.jurusan.setText("")
                            binding.jenisKelamin.setText("") // DITAMBAHKAN
                            binding.alamat.setText("") // DITAMBAHKAN
                            Toast.makeText(this, "Data Tersimpan", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
                        }
                    }
            }

            R.id.logout -> {
                // Logout user
                AuthUI.getInstance()
                    .signOut(this)
                    .addOnCompleteListener(object : OnCompleteListener<Void> {
                        override fun onComplete(p0: Task<Void>) {
                            Toast.makeText(this@MainActivity, "Logout Berhasil", Toast.LENGTH_SHORT).show()
                            val intent = Intent(applicationContext, LoginActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    })
            }

            R.id.showdata -> {
                startActivity(Intent(this@MainActivity, MyListData::class.java))
            }
        }
    }
}