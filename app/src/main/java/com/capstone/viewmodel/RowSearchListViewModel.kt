package com.capstone.viewmodel

import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

data class RowSearchListViewModel(val fragment: Fragment) : ViewModel() {

    // 상품 이미지
    // imageViewSearchProduct
    val imageViewSearchProductBitmap = MutableLiveData("")

    // 제목
    // textViewSearchProductName - text
    val textViewSearchProductNameText = MutableLiveData("")

    // 포인트 가격
    // textViewSearchProductPrice - text
    val textViewSearchProductPriceText = MutableLiveData("")

    // 리뷰 평점
    // textViewSearchProductReview - text
    val textViewSearchProductReviewText = MutableLiveData("")

    // 찜 여부 상태
    // imageButtonSearchSetWishList - srcCompact
    val imageButtonSearchSetWishListSrcCompact = MutableLiveData(false)

    // 찜 목록 추가/제거 버튼 동작
    // imageButtonSearchSetWishList - onClick
    fun imageButtonSearchSetWishListOnClick() {

    }

}
