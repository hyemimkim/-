package com.capstone.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.MyReViewPagerFragment

class RowReviewPossibleViewModel(val myReviewPagerFragment : MyReViewPagerFragment) : ViewModel() {

    val textViewProductNameText = MutableLiveData("")
    val textViewProductContentText = MutableLiveData("")


//    fun buttonReviewOnClick(){
//        myReviewPagerFragment.goToReview()
//    }
}