package com.example.mobiletest.bean

sealed class Response<out T> {
    data object Loading : Response<Nothing>()
    data class Success<T>(val data: T) : Response<T>()
    data class Failed<T>(val exception: Throwable) : Response<T>()
}