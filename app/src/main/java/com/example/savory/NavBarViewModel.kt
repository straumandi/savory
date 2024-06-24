// NavBarViewModel.kt
// This file contains the NavBarViewModel class that is used to manage the visibility of the bottom navigation bar.
// Last change: 24.06.2024
// Authors: Andreas Armanious, Benedikt Schmatz

package com.example.savory

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class NavBarViewModel : ViewModel() {
    private val _isNavBarVisible = MutableLiveData(true)
    val isNavBarVisible: LiveData<Boolean> = _isNavBarVisible

    fun setNavBarVisible(isVisible: Boolean) {
        _isNavBarVisible.value = isVisible
    }
}
