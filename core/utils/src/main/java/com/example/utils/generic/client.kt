package com.example.utils.generic

import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.URLProtocol
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun httpClient(socketTimeout : Long , connectTimeout : Long , requestTimeout : Long) =
    HttpClient {
        install(ContentNegotiation){
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(DefaultRequest){
            url{
                protocol = URLProtocol.HTTPS
                host =  "jcoderbackend-production.up.railway.app/"
            }
        }
        install(HttpTimeout){
            requestTimeoutMillis = requestTimeout
            connectTimeoutMillis = connectTimeout
            socketTimeoutMillis = socketTimeout
        }
    }
