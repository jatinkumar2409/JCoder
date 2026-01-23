package com.example.updates_data.impls

import android.util.Log
import com.example.updates_domain.repo.loadUpdatesRepo
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.Update
import com.example.utils.generic.httpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class loadUpdatesImpl() : loadUpdatesRepo{
    private val client = httpClient(
        socketTimeout = 15_000 , connectTimeout = 12_000 , requestTimeout = 15_000
    )
    override suspend fun getUpdates(userId: String) : Result<List<Update>> {
       return try {
          Result.Success(client.get("/getUpdates?userId=$userId").body<List<Update>>())
        }catch (e : Exception){
           Log.d("tag122" , "Exception at get updates is ${e.message}")
           Result.Failure(e.message.toString())
        }
    }
}