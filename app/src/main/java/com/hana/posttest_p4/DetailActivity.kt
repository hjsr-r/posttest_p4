package com.hana.posttest_p4

import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.hana.posttest_p4.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var appExecutors: AppExecutor
    private lateinit var wargaDao: WargaDao
    private var currentWarga: Warga? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()
        wargaDao = AppDatabase.getDatabase(this).wargaDao()

        currentWarga = if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra("warga_data", Warga::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("warga_data")
        }


        currentWarga?.let {
            populateFields(it)
        }

        binding.btnUpdate.setOnClickListener {
            updateData()
        }

        binding.btnDelete.setOnClickListener {
            deleteData()
        }
    }

    private fun populateFields(warga: Warga) {
        binding.apply {
            etNama.setText(warga.nama)
            etNik.setText(warga.nik)
            etKab.setText(warga.kabupaten)
            etKec.setText(warga.kecamatan)
            etDesa.setText(warga.desa)
            etRt.setText(warga.rt)
            etRw.setText(warga.rw)
        }
    }

    private fun updateData() {
        binding.apply {
            val updatedWarga = currentWarga?.copy(
                nama = etNama.text.toString(),
                nik = etNik.text.toString(),
                kabupaten = etKab.text.toString(),
                kecamatan = etKec.text.toString(),
                desa = etDesa.text.toString(),
                rt = etRt.text.toString(),
                rw = etRw.text.toString()
            )

            if (updatedWarga != null) {
                appExecutors.diskIO.execute {
                    wargaDao.update(updatedWarga)
                    runOnUiThread {
                        Toast.makeText(this@DetailActivity, "Data berhasil diupdate!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            }
        }
    }

    private fun deleteData() {
        currentWarga?.let {
            appExecutors.diskIO.execute {
                wargaDao.delete(it)
                runOnUiThread {
                    Toast.makeText(this@DetailActivity, "Data berhasil dihapus!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}