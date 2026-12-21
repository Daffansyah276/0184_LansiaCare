package com.example.lansiacare.data.repository

sealed class Resource<out T> {
    data object Loading : Resource<Nothing>()
    data class Success<T>(val data: T, val message: String? = null) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}
