package com.example.utils.postUtils

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.utils.postUtils.PostUploader.client
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.URLProtocol
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.File

object PostUploader : KoinComponent {
   val client = HttpClient(OkHttp) {
       install(ContentNegotiation){
           json(Json {
               ignoreUnknownKeys = true
           })
       }
            install(HttpTimeout){
                connectTimeoutMillis = 120_000
                requestTimeoutMillis = 300_000
                socketTimeoutMillis = 300_000
            }
       install(DefaultRequest){
           url{
               protocol = URLProtocol.HTTP
               host =  "192.168.75.241"
               port = 8080
           }

       }
   }
    val context : Context by inject()

    suspend fun uplaodPost(uris : List<Uri>, caption : String, tags : String, token : String , contentType : String) : String {
        Log.d("tag", "uplaodPost: content type  is &${contentType}&")
       when(contentType){
           "image" -> return uploadImages(uris , caption , tags , token , contentType)
            "video" -> return uploadVideo(uris.first() , caption , tags , token , contentType)
             "text" -> return uploadText(caption , tags , token , contentType)
            else -> throw Exception("Invalid content type")
       }
    }
}

private suspend fun uploadImages(uris : List<Uri>, caption : String, tags : String, token : String , contentType : String) : String{
    val files: List<File> = ImageCompresser.compressImages(PostUploader.context, uris)
    val response = client.post("/uploadPost") {
        setBody(
            MultiPartFormDataContent(
                formData {
                    append("caption", caption)
                    append("tags", tags)
                    append("token", token)
                    append("contentType" , contentType)
                    files.forEach { it ->
                        append(
                            key = "images",
                            value = it.readBytes(),
                            headers = Headers.build {
                                append(
                                    HttpHeaders.ContentDisposition,
                                    "form-data; name=\"images\"; filename=\"${it}.jpg\""
                                )
                                append(
                                    HttpHeaders.ContentType,
                                    ContentType.Image.JPEG.toString()
                                )
                            }
                        )
                    }
                }
            )
        )

    }
    return response.bodyAsText()
}

private suspend fun uploadVideo(videoUri : Uri , caption : String, tags : String, token : String , contentType : String) : String{
    val file = VideoCompressor.compressVideo(videoUri , PostUploader.context)
    val response = client.post("/uploadPost") {
        setBody(
            MultiPartFormDataContent(
                formData {
                    append("caption", caption)
                    append("tags", tags)
                    append("token", token)
                    append("contentType" , contentType)
                    append(
                        key = "video",
                        value = file.readBytes(),
                        headers = Headers.build {
                            append(
                                HttpHeaders.ContentDisposition,
                                "fileName=${file.name}"
                            )
                            append(
                                HttpHeaders.ContentType,
                                ContentType.Video.MP4.toString()
                            )
                        }
                    )

                }
            )
        )

    }
    return response.bodyAsText()
}

private suspend fun uploadText(text : String , tags : String , token : String , contentType : String) : String{
    val response = client.post("/uploadPost"){
        setBody(
            MultiPartFormDataContent(
                formData {
                    append("caption" , text)
                    append("tags" , tags)
                    append("token" , token)
                    append("contentType" , contentType)
                }
            )
        )
    }
    return response.bodyAsText()
}