package com.capstone.viewmodel

import androidx.lifecycle.ViewModel
import com.capstone.ui.MyViewPagerFragment
import com.capstone.ui.ViewPagerFragment


data class MyViewPagerViewModel(val myViewPagerFragment: MyViewPagerFragment) : ViewModel() {
}