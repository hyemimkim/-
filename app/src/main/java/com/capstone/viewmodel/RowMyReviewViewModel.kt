package com.capstone.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.MyReViewPagerFragment

class RowMyReviewViewModel (val myReviewPagerFragment : MyReViewPagerFragment) : ViewModel()  {

    val textViewProductNameText = MutableLiveData("")
    val textViewProductContentText = MutableLiveData("")
    val ratingValue =  MutableLiveData<Float>(0f)
    val ratingText = MutableLiveData("")

}