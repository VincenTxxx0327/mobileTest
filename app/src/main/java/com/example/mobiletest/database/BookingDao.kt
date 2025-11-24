package com.example.mobiletest.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mobiletest.bean.BookingData


@Dao
interface BookingDao {

    @Query("SELECT * FROM booking ORDER BY expiryTime DESC LIMIT 1")
    suspend fun loadBooking(): BookingData?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBooking(booking: BookingData)

    @Query("DELETE FROM booking")
    suspend fun clearBooking()
}