package com.example.mobiletest.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobiletest.bean.Response
import com.example.mobiletest.bean.BookingData
import com.example.mobiletest.repository.BookingRepository
import kotlinx.coroutines.launch

class BookingViewModel : ViewModel() {
    private val _uiState = MutableLiveData<Response<BookingData>>()
    val uiState: LiveData<Response<BookingData>> = _uiState

    private val repository by lazy { BookingRepository() }

    fun fetchData(context: Context) {
        viewModelScope.launch {
            repository.fetchData(context)
                .collect { result ->
                    _uiState.value = result
                }
        }
    }
    fun fetchNewData(context: Context) {
        viewModelScope.launch {
            repository.fetchNewData(context)
                .collect { result ->
                    _uiState.value = result
                }
        }
    }
}