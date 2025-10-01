package com.capstone.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.UserInfoFragment


data class UserInfoViewModel(val userInfoFragment: UserInfoFragment) : ViewModel() {

    // 프로필 등록
    fun profileClick(){
        userInfoFragment.profileGo()
    }

    // 지역 변경
    fun areaModClick() {
        userInfoFragment.areaModGo()
    }

    // 작성 글 보기
    fun myWriteClick(){
        userInfoFragment.myWriteGo()
    }

    // 로그아웃
    fun logoutClick(){
        userInfoFragment.doLogout()
    }

    // 찜 목록
    fun wichClick(){
        userInfoFragment.wishGo()
    }

    // 사용자 이름 설정
    val textViewUserNameText = MutableLiveData("")

    // 포인트
    val textViewPointText = MutableLiveData("")

    // 리뷰 평점
    val textViewReviewText = MutableLiveData("")


    // 포인트 내역 화면 이동
    fun pointClick(){
        userInfoFragment.goPoint()
    }

    // 리뷰 내역 화면 이동
    fun reviewClick(){
        userInfoFragment.goReview()
    }
}