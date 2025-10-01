package com.capstone.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.PointFragment

class RowPointViewModel (val pointFragment: PointFragment) : ViewModel(){

    val textViewRowTipTitleText = MutableLiveData("")
}