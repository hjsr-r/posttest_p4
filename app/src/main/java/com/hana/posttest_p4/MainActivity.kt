package com.hana.posttest_p4

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.hana.posttest_p4.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase
    private lateinit var wargaDao: WargaDao
    private lateinit var appExecutors: AppExecutor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()
        db = AppDatabase.getDatabase(applicationContext)
        wargaDao = db.wargaDao()

        setupDropdown()
        setupListeners()
        observeWargaData()
    }

    private fun setupDropdown() {
        val statusOptions = arrayOf("Belum Menikah", "Menikah", "Cerai")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, statusOptions)
        binding.autoCompleteStatusPernikahan.setAdapter(adapter)
        binding.autoCompleteStatusPernikahan.setText(statusOptions[0], false)
    }

    private fun setupListeners() {
        binding.btnSimpan.setOnClickListener {
            saveData()
        }
        binding.btnReset.setOnClickListener {
            appExecutors.diskIO.execute {
                wargaDao.deleteAll()
                runOnUiThread {
                    Toast.makeText(this, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun saveData() {
        binding.apply {
            val nama = nama.text.toString().trim()
            val nik = nik.text.toString().trim()
            val kab = kab.text.toString().trim()
            val kec = kec.text.toString().trim()
            val desa = desa.text.toString().trim()
            val rt = rt.text.toString().trim()
            val rw = rw.text.toString().trim()
            val status = autoCompleteStatusPernikahan.text.toString()

            val selectedRadioId = radiogrup.checkedRadioButtonId
            val jenisKelamin = if (selectedRadioId != -1) {
                findViewById<RadioButton>(selectedRadioId).text.toString()
            } else { "" }

            if (nama.isEmpty() || nik.isEmpty() || kab.isEmpty() || kec.isEmpty() || desa.isEmpty() || rt.isEmpty() || rw.isEmpty()) {
                Toast.makeText(this@MainActivity, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
                return
            }

            val newWarga = Warga(nama = nama, nik = nik, kabupaten = kab, kecamatan = kec, desa = desa, rt = rt, rw = rw, jenisKelamin = jenisKelamin, statusPernikahan = status)

            appExecutors.diskIO.execute {
                wargaDao.insert(newWarga)
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    clearFields()
                }
            }
        }
    }

    private fun observeWargaData() {
        val wargaList: LiveData<List<Warga>> = wargaDao.getAllWarga()
        wargaList.observe(this, Observer { list ->
            val displayList = if (list.isEmpty()) {
                listOf("Belum ada data warga yang tersimpan.")
            } else {
                list.mapIndexed { index, warga ->
                    "${index + 1}. ${warga.nama} (${warga.jenisKelamin}) - ${warga.statusPernikahan}\n" +
                            "   NIK: ${warga.nik}\n" +
                            "   Alamat: RT ${warga.rt}/RW ${warga.rw}, ${warga.desa}, ${warga.kecamatan}, ${warga.kabupaten}"
                }
            }
            binding.lvRoomDb.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, displayList)

            if (list.isNotEmpty()) {
                binding.lvRoomDb.setOnItemClickListener { _, _, position, _ ->
                    val selectedWarga = list[position]
                    val detailIntent = Intent(this@MainActivity, DetailActivity::class.java)
                    detailIntent.putExtra("warga_data", selectedWarga)
                    startActivity(detailIntent)
                }
            } else {
                binding.lvRoomDb.onItemClickListener = null
            }
        })
    }

    private fun clearFields() {
        binding.apply {
            nama.text.clear()
            nik.text.clear()
            kab.text.clear()
            kec.text.clear()
            desa.text.clear()
            rt.text.clear()
            rw.text.clear()
            radiogrup.check(R.id.rbt1)
            autoCompleteStatusPernikahan.setText("Belum Menikah", false)
            nama.requestFocus()
        }
    }
}