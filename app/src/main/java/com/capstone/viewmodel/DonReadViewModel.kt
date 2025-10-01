package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.DonReadFragment
import com.capstone.ui.TipReadFragment
import com.google.android.material.appbar.MaterialToolbar

class DonReadViewModel (val donReadFragment: DonReadFragment) : ViewModel(){

    // 뒤로 가기
    companion object {
        @JvmStatic
        @BindingAdapter("onNavigationClickTipRead")
        fun onNavigationClickTipRead(
            materialToolbar: MaterialToolbar,
            donReadFragment: DonReadFragment
        ) {
            materialToolbar.setNavigationOnClickListener {
                donReadFragment.movePrevFragment()
            }
        }
    }


    // 작성자
    val textFieldTipReadName = MutableLiveData(" ")
    // 시간
    val textFieldTipReadTime = MutableLiveData(" ")
    // 제목
    val textFieldTipReadTitle = MutableLiveData(" ")
    // 내용
    val textFieldTipReadContent = MutableLiveData(" ")
    // 포인드
    val textFieldTipReadPoint = MutableLiveData(" ")
}