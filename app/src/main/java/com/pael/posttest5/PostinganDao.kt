package com.pael.posttest5

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PostinganDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(postingan: Posting) // Menggunakan model Posting

    @Update
    fun update(postingan: Posting) // Menggunakan model Posting

    @Delete
    fun delete(postingan: Posting) // Menggunakan model Posting

    @Query("SELECT * from tabel_posting ORDER BY id DESC")
    fun getAllPostingan(): LiveData<List<Posting>> // Menggunakan model Posting

    @Query("SELECT * from tabel_posting WHERE id = :id")
    fun getPostinganById(id: Int): LiveData<Posting> // Menggunakan model Posting
}