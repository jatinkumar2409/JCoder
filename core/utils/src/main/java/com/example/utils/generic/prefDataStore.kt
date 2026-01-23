package com.example.utils.generic

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first


private val Context.datastore by preferencesDataStore("jCoder")

class prefDataStore(private val context: Context) {
    private val settingsKey = booleanPreferencesKey("isDarkMode")

    suspend fun saveMode(isDarkMode : Boolean) {
       context.datastore.edit {
            it[settingsKey] = isDarkMode
        }
    }
    suspend fun getMode() : Boolean{
        return context.datastore.data.first()[settingsKey] ?: false
    }
    suspend fun deleteToken(){
        context.datastore.edit {
            it.remove(settingsKey)
        }
    }
}