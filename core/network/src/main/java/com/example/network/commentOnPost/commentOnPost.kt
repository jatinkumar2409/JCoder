package com.example.network.commentOnPost

import android.util.Log
import com.example.utils.dataModels.Comment
import com.example.utils.dataModels.Result
import com.example.utils.generic.httpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

class commentOnPost{
    val client = httpClient( socketTimeout = 60000L , connectTimeout = 12000L , requestTimeout = 60000L)

    suspend fun loadComments(postId : String) : Result<List<Comment>>{
        try {
            val response = client.get("/getComments?postId=$postId")
            return Result.Success(response.body<List<Comment>>())
        }catch (e : Exception){
            Log.d("tag1234" , e.message.toString())
           return Result.Failure(e.message.toString())
        }
    }

    suspend fun addComment(comment: Comment , token : String) : Result<Comment>{
        try {
            val respoonse = client.post("/addComment") {
                headers.append("token" , token)
                contentType(ContentType.Application.Json)
                setBody(comment)
            }
            if (respoonse.status.isSuccess()) return Result.Success(respoonse.body<Comment>())
            else return Result.Failure("Something went wrong")
        }catch (e : Exception){
            return Result.Failure(e.message.toString())
        }
    }

    suspend fun deleteComment(commentId : String , token: String) : Result<Boolean>{
        return try {
            val response = client.get("/deleteComment?token=$token&commentId=$commentId"){
                headers.append("token" , token)
            }
            if (response.status.isSuccess()) Result.Success(true)
            else Result.Failure("Something went wrong")
        }catch (e : Exception){
            Log.d("tag1212" , "Exc at deleting comment is ${e.message}")
            Result.Failure(e.message.toString())
        }
    }
}