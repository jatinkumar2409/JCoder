package com.example.auth_domain.repo

interface verifyUser {
    suspend fun verifyUser(idToken : String ,  onSucess : () -> Unit , onError : (String) -> Unit)
}