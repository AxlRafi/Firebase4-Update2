package com.example.firebase4

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.firebase4.databinding.ActivityMyListDataBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

// Implementasikan interface dari adapter
class MyListData : AppCompatActivity(), RecyclerViewAdapter.dataListener {

    private lateinit var binding: ActivityMyListDataBinding
    private var recyclerView: RecyclerView? = null
    private var adapter: RecyclerViewAdapter? = null
    private var layoutManager: RecyclerView.LayoutManager? = null

    // Ganti jadi private val
    private val database = FirebaseDatabase.getInstance()
    private val dataMahasiswa = ArrayList<data_mahasiswa>()
    private var auth: FirebaseAuth? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyListDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        recyclerView = binding.datalist

        // JUDUL DIATUR DI SINI
        supportActionBar?.title = "Data Mahasiswa"

        auth = FirebaseAuth.getInstance()
        setupRecyclerView()
        getData()
    }

    private fun getData() {
        Toast.makeText(this, "Mohon tunggu sebentar...", Toast.LENGTH_SHORT).show()

        val userID = auth?.currentUser?.uid ?: return
        val reference = database.reference.child("Admin").child(userID).child("Mahasiswa")

        reference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                dataMahasiswa.clear() // Hapus data lama
                if (snapshot.exists()) {
                    for (item in snapshot.children) {
                        val mahasiswa = item.getValue(data_mahasiswa::class.java)
                        mahasiswa?.key = item.key
                        if (mahasiswa != null) dataMahasiswa.add(mahasiswa)
                    }
                }

                // Saat membuat adapter, passing 'this' sebagai listener
                adapter = RecyclerViewAdapter(dataMahasiswa, this@MyListData, this@MyListData)
                recyclerView?.adapter = adapter
                adapter?.notifyDataSetChanged() // Cukup panggil ini sekali

                if (dataMahasiswa.isNotEmpty()) {
                    Toast.makeText(applicationContext, "Data Berhasil Dimuat", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(applicationContext, "Data Gagal Dimuat", Toast.LENGTH_SHORT).show()
                Log.e("MyListData", "${error.details} ${error.message}")
            }
        })
    }

    private fun setupRecyclerView() {
        layoutManager = LinearLayoutManager(this)
        recyclerView?.layoutManager = layoutManager
        recyclerView?.setHasFixedSize(true)

        val itemDecoration = DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        itemDecoration.setDrawable(ContextCompat.getDrawable(this, R.drawable.line)!!)
        recyclerView?.addItemDecoration(itemDecoration)
    }

    // Fungsi ini wajib ada karena kita mengimplementasikan interface
    override fun onDeleteData(data: data_mahasiswa?, position: Int) {
        val userID = auth?.currentUser?.uid
        val reference = database.reference

        if (userID != null && data != null && data.key != null) {
            reference.child("Admin")
                .child(userID)
                .child("Mahasiswa")
                .child(data.key!!)
                .removeValue()
                .addOnSuccessListener {
                    Toast.makeText(this, "Data Berhasil Dihapus", Toast.LENGTH_SHORT).show()
                    // List akan otomatis ter-update karena addValueEventListener
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal Menghapus Data", Toast.LENGTH_SHORT).show()
                }
        }
    }
}