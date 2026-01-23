package com.example.settings_ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utils.generic.prefDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsScreenViewModel(private val dataStore: prefDataStore) : ViewModel() {
    private val isDarkMode_ = MutableStateFlow(false)
    val isDarkMode = isDarkMode_.asStateFlow()
    init {
        getMode()
    }
    fun changeAppMode(){
        viewModelScope.launch {
            isDarkMode_.value = !isDarkMode_.value
            dataStore.saveMode(isDarkMode_.value)
        }
    }
    fun getMode(){
        viewModelScope.launch {
            isDarkMode_.value = dataStore.getMode()
        }
    }
}