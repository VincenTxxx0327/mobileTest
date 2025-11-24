package com.example.mobiletest.bean

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import java.io.Serializable

@Entity(tableName = "booking")
@TypeConverters(SegmentListConverter::class)
data class BookingData @JvmOverloads constructor(
    @PrimaryKey // Room主键
    @SerializedName("shipReference")
    var shipReference: String = "",

    @SerializedName("shipToken")
    var shipToken: String = "",

    @SerializedName("canIssueTicketChecking")
    var canIssueTicketChecking: Boolean = false,

    @SerializedName("expiryTime")
    var expiryTime: String = "",

    @SerializedName("duration")
    var duration: Int = 0,

    @SerializedName("segments")
    var segments: List<Segment> = emptyList(),

    var fetchTime: Long = System.currentTimeMillis()
) : Serializable {
    fun isCacheExpired(): Boolean {
        val expiryMillisStr = expiryTime.takeIf { it.isNotEmpty() } ?: System.currentTimeMillis().toString()
        val expiryMillis = expiryMillisStr.toLong()
        val result = System.currentTimeMillis() - expiryMillis > 0
        println("cacheExpired: $result , nowTime: ${System.currentTimeMillis()} , expiryTime: $expiryMillis")
        return result
    }
}


data class Segment(
    @SerializedName("id")
    var id: Int = 0,

    @SerializedName("originAndDestinationPair")
    @Embedded
    var originDestPair: OriginDestinationPair = OriginDestinationPair()
) : Serializable


data class OriginDestinationPair(
    @SerializedName("destination")
    var destination: Location = Location(),

    @SerializedName("destinationCity")
    var destinationCity: String = "",

    @SerializedName("origin")
    var origin: Location = Location(),

    @SerializedName("originCity")
    var originCity: String = ""
) : Serializable


data class Location(
    @SerializedName("code")
    var code: String = "",

    @SerializedName("displayName")
    var displayName: String = "",

    @SerializedName("url")
    var url: String = ""
) : Serializable

/**
 * Room类型转换器：将List<Segment>转为JSON字符串存储
 */
class SegmentListConverter {
    @TypeConverter
    fun fromSegmentList(segments: List<Segment>): String {
        return gson.toJson(segments)
    }

    @TypeConverter
    fun toSegmentList(json: String): List<Segment> {
        val type = object : TypeToken<List<Segment>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    companion object {
        private val gson = Gson()
    }
}