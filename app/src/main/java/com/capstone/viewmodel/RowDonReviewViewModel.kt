package com.capstone.viewmodel

import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class RowDonReviewViewModel(val fragment: Fragment) : ViewModel() {

    // 제목
    // textViewSearchProductName - text
    val textViewSearchProductNameText = MutableLiveData("")

    // 포인트 가격
    // textViewSearchProductPrice - text
    val textViewSearchProductPriceText = MutableLiveData("")

    // 리뷰 평점
    // textViewSearchProductReview - text
    val textViewSearchProductReviewText = MutableLiveData("")
}