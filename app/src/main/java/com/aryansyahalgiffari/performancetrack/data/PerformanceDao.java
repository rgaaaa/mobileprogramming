package com.aryansyahalgiffari.performancetrack.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update; // 1. Pastikan yang ini ter-import di bagian atas

import java.util.List;

@Dao
public interface PerformanceDao {

    @Insert
    void insert(Performance performance);

    // 2. TAMBAHKAN BARIS INI BIAR ADAPTER BISA UPDATE DATA NYATA
    @Update
    void update(Performance performance);

    @Query("SELECT * FROM performance ORDER BY id DESC")
    List<Performance> getAll();
}