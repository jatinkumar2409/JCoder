package com.example.utils.dataModels

sealed class Result< out T>{
    class Success<T>(val data : T) : Result<T>()
    class Loading : Result<Nothing>()
    class Failure(val e : String) : Result<Nothing>()
}
