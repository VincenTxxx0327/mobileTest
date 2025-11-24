package com.example.mobiletest.service

import android.content.Context
import com.example.mobiletest.bean.BookingData
import com.example.mobiletest.bean.Location
import com.example.mobiletest.bean.OriginDestinationPair
import com.example.mobiletest.bean.Response
import com.example.mobiletest.bean.Segment
import com.example.mobiletest.utils.AssetsReader
import java.util.Random

interface IDataFetch {
    fun fetchBookingData(context: Context, type: Resource): Response<BookingData>
}

/**
 * 从Assets目录下获取数据源
 */
class AssetsFileFetcher : IDataFetch {

    override fun fetchBookingData(context: Context, type: Resource): Response<BookingData> {
        return try {
            val fileName = "booking.json"
            val json = AssetsReader(context).readTextFile(fileName)
            if (json.isNullOrEmpty()) {
                Response.Failed(Exception("assets file is empty"))
            } else {
                val data = AssetsReader(context).readJsonFile<BookingData>(fileName)
                Response.Success(data)
            }
        } catch (e: Exception) {
            Response.Failed(e)
        }
    }
}

/**
 * 从远程获取数据源
 */
class RemoteFetcher : IDataFetch {
    override fun fetchBookingData(context: Context, type: Resource): Response<BookingData> {
        return try {
            Response.Success(
                BookingData(
                    segments = arrayListOf(
                        Segment(
                            Random().nextInt(10000),
                            OriginDestinationPair(
                                destination = Location("code ${Random().nextInt(100)}", "DisplayName ${Random().nextInt(100)}"),
                                origin = Location("code ${Random().nextInt(100)}", "DisplayName ${Random().nextInt(100)}")
                            )
                        )
                    )
                )
            )
        } catch (e: InterruptedException) {
            return Response.Failed(Exception("no data"))
        }
    }
}

enum class Resource {
    ASSETS,
    REMOTE
}

class DataFetchService : IDataFetch {

    override fun fetchBookingData(context: Context, type: Resource): Response<BookingData> {
        return when (type) {
            Resource.ASSETS -> AssetsFileFetcher().fetchBookingData(context, type)
            Resource.REMOTE -> RemoteFetcher().fetchBookingData(context, type)
        }
    }
}