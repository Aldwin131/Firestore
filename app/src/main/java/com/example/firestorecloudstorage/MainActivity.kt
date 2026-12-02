package com.example.firestorecloudstorage

import android.os.Bundle
import android.util.Log
import android.widget.SimpleAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.firestorecloudstorage.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    var dataProvinsi: MutableList<Map<String, String>> = ArrayList()
    lateinit var lvAdapter: SimpleAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = Firebase.firestore

        lvAdapter = SimpleAdapter(
            this,
            dataProvinsi,
            android.R.layout.simple_list_item_2,
            arrayOf("Pro", "Ibu"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )
        binding.lvData.adapter = lvAdapter

        readData(db)

        binding.btSimpan.setOnClickListener {
            tambahData(
                db,
                binding.etProvinsi.text.toString(),
                binding.etIbukota.text.toString()
            )
        }

        binding.lvData.setOnItemLongClickListener { parent, view, position, id ->
            val namaProvinsi = dataProvinsi[position]["Pro"]
            if (namaProvinsi != null) {
                db.collection("tbProvinsi")
                    .document(namaProvinsi)
                    .delete()
                    .addOnSuccessListener {
                        Log.d("Firebase", "$namaProvinsi Berhasil dihapus")
                        readData(db)
                    }
                    .addOnFailureListener {
                        Log.w("Firebase", it.message.toString())
                    }
            }
            true
        }
    }

    fun tambahData(db: FirebaseFirestore, provinsi: String, ibukota: String) {
        val dataBaru = dtProvinsi(provinsi, ibukota)
        db.collection("tbProvinsi")
            .document(dataBaru.provinsi)
            .set(dataBaru)
            .addOnSuccessListener {
                binding.etProvinsi.setText("")
                binding.etIbukota.setText("")
                Log.d("Firebase", "${dataBaru.provinsi} Berhasil ditambahkan")
                readData(db)
            }
            .addOnFailureListener {
                Log.d("Firebase", it.message.toString())
            }
    }

    fun readData(db: FirebaseFirestore) {
        db.collection("tbProvinsi").get()
            .addOnSuccessListener { result ->
                dataProvinsi.clear()
                for (item in result) {
                    val dt: MutableMap<String, String> = HashMap(2)
                    dt["Pro"] = item.data["provinsi"].toString()
                    dt["Ibu"] = item.data["ibukota"].toString()
                    dataProvinsi.add(dt)
                }
                lvAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Log.d("Firebase", it.message.toString())
            }
    }
}