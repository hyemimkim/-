package com.capstone.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.ViewPagerFragment

data class ViewPagerViewModel(val viewPagerFragment: ViewPagerFragment) : ViewModel() {
}