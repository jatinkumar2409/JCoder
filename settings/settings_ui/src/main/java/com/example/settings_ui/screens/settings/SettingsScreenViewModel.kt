package com.example.settings_ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utils.Theme
import com.example.utils.applyTheme
import com.example.utils.generic.prefDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsScreenViewModel(private val dataStore: prefDataStore) : ViewModel() {
   val theme = dataStore.theme.stateIn(
       viewModelScope , SharingStarted.WhileSubscribed(5000) , Theme.SYSTEM
   )
    fun setTheme(mode : Theme){
        viewModelScope.launch {
            dataStore.saveMode(mode)
            applyTheme.applyTheme(mode)
        }
    }
}