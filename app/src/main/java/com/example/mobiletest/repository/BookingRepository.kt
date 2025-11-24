package com.example.mobiletest.repository

import android.content.Context
import com.example.mobiletest.bean.BookingData
import com.example.mobiletest.bean.Response
import com.example.mobiletest.database.AppRoomDatabase
import com.example.mobiletest.service.DataFetchService
import com.example.mobiletest.service.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class BookingRepository {

    private val dataFetchService = DataFetchService()

    fun fetchData(context: Context): Flow<Response<BookingData>> = flow {
        emit(Response.Loading)

        val cacheData = withContext(Dispatchers.IO) {
            AppRoomDatabase.getInstance(context).bookingDao().loadBooking()
        }
        println("fetchData exist cache: ${cacheData != null} ")
        if (cacheData != null && !cacheData.isCacheExpired()) {
            //直接使用有效期内的缓存
            println("fetchData fetch cache")
            emit(Response.Success(cacheData))
        } else {
            //未找到缓存或已经过期无效
            println("fetchData fetch assets/remote")
            when (val remoteResult = dataFetchService.fetchBookingData(context, Resource.ASSETS)) {
                is Response.Success -> {
                    withContext(Dispatchers.IO) {
                        //TODO 针对时效性做代码处理，模拟5分钟内使用缓存，超出则重新获取
                        remoteResult.data.expiryTime = (System.currentTimeMillis() + 5 * 60 * 1000L).toString()
                        println("save expiryTime: ${remoteResult.data.expiryTime} ")
                        AppRoomDatabase.getInstance(context).bookingDao().saveBooking(remoteResult.data)
                    }
                    emit(remoteResult)
                }

                is Response.Failed -> emit(remoteResult)
                else -> emit(Response.Failed(IllegalStateException("Unknown error occurred")))
            }
        }
    }.catch { e ->
        emit(Response.Failed(e))
    }.flowOn(Dispatchers.IO)

    fun fetchNewData(context: Context): Flow<Response<BookingData>> = flow {
        emit(Response.Loading)

        println("fetchNewData fetch mock remote")
        when (val remoteResult = dataFetchService.fetchBookingData(context, Resource.REMOTE)) {
            is Response.Success -> {
                withContext(Dispatchers.IO) {
                    val cacheData = AppRoomDatabase.getInstance(context).bookingDao().loadBooking()
                    val tempList = ArrayList(remoteResult.data.segments)
                    tempList.addAll(0, cacheData?.segments ?: emptyList())
                    remoteResult.data.segments = tempList
                    //TODO 针对时效性做代码处理，模拟5分钟内使用缓存，超出则重新获取
                    remoteResult.data.expiryTime = (System.currentTimeMillis() + 5 * 60 * 1000L).toString()
                    println("save expiryTime: ${remoteResult.data.expiryTime} ")
                    AppRoomDatabase.getInstance(context).bookingDao().clearBooking()
                    AppRoomDatabase.getInstance(context).bookingDao().saveBooking(remoteResult.data)
                }
                emit(remoteResult)
            }

            is Response.Failed -> emit(remoteResult)
            else -> emit(Response.Failed(IllegalStateException("Unknown error occurred")))
        }
    }.catch { e ->
        emit(Response.Failed(e))
    }.flowOn(Dispatchers.IO)
}