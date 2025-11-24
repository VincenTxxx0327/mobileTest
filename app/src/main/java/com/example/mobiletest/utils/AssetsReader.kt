package com.example.mobiletest.utils

import android.content.Context
import com.google.gson.Gson
import java.io.BufferedReader
import java.io.InputStreamReader

class AssetsReader(private val context: Context) {
    companion object {
        val gson = Gson()
    }

    /**
     * 同步读取assets中的文本文件
     */
    fun readTextFile(fileName: String): String {
        return try {
            val inputStream = context.assets.open(fileName)
            val reader = BufferedReader(InputStreamReader(inputStream))
            val content = StringBuilder()
            var line: String?

            while (reader.readLine().also { line = it } != null) {
                content.append(line)
            }

            reader.close()
            inputStream.close()
            content.toString()
        } catch (e: Exception) {
            throw RuntimeException("Error reading asset file: $fileName", e)
        }
    }

    /**
     * 读取JSON文件并解析为指定类型对象
     */
    inline fun <reified T> readJsonFile(fileName: String): T {
        val jsonString = readTextFile(fileName)
        return gson.fromJson(jsonString, T::class.java)
    }

}