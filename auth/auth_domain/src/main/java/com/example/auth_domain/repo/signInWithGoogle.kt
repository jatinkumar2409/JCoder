package com.example.auth_domain.repo

import android.content.Context
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialOption

interface signInWithGoogle {
    suspend fun googleSignIn(context : Context, onSuccess :(String) -> Unit , onError : (String) -> Unit)
}