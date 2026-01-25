package com.example.utils.generic

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.utils.Theme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.datastore by preferencesDataStore("jCoder")
class prefDataStore(private val context: Context){

    private val themeKey = stringPreferencesKey("theme")

    suspend fun saveMode(mode : Theme) {
       context.datastore.edit {
            it[themeKey] = mode.name
        }
    }
   val theme = context.datastore.data.map {
            when(it[themeKey]){
                "LIGHT" -> Theme.LIGHT
                "DARK" -> Theme.DARK
                else -> Theme.SYSTEM
            }
        }
    }

