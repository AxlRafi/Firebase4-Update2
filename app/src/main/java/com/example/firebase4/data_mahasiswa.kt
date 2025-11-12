package com.example.firebase4

class data_mahasiswa {
    //Deklarasi Variable
    var nim: String? = null
    var nama: String? = null
    var jurusan: String? = null
    var jenisKelamin: String? = null // DITAMBAHKAN
    var alamat: String? = null // DITAMBAHKAN
    var key: String? = null

    //Membuat Konstuktor kosong untuk membaca data snapshot
    constructor() {}

    //Konstruktor dengan beberapa parameter, untuk mendapatkan Input Data dari User
    constructor(
        nim: String?,
        nama: String?,
        jurusan: String?,
        jenisKelamin: String?, // DITAMBAHKAN
        alamat: String? // DITAMBAHKAN
    ) {
        this.nim = nim
        this.nama = nama
        this.jurusan = jurusan
        this.jenisKelamin = jenisKelamin // DITAMBAHKAN
        this.alamat = alamat // DITAMBAHKAN
    }
}