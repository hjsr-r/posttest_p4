package com.hana.posttest_p4

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface WargaDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(warga: Warga)

    @Update
    fun update(warga: Warga)

    @Delete
    fun delete(warga: Warga)

    @Query("DELETE FROM warga_table")
    fun deleteAll()

    @Query("SELECT * FROM warga_table ORDER BY id ASC")
    fun getAllWarga(): LiveData<List<Warga>>

    @Query("SELECT * FROM warga_table WHERE id = :wargaId")
    fun getWargaById(wargaId: Int): Warga
}