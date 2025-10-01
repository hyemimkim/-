package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.TipReadFragment
import com.google.android.material.appbar.MaterialToolbar

class TipReadViewModel(val tipReadFragment: TipReadFragment) : ViewModel(){

    // 뒤로 가기
    companion object {
        @JvmStatic
        @BindingAdapter("onNavigationClickTipRead")
        fun onNavigationClickTipRead(
            materialToolbar: MaterialToolbar,
            tipReadFragment: TipReadFragment
        ) {
            materialToolbar.setNavigationOnClickListener {
                tipReadFragment.movePrevFragment()
            }
        }
    }

    // 댓글 입력 버튼
    fun buttonReplyOnClick(){
        tipReadFragment.sendReplyView()
    }

    // 작성자
    val textFieldTipReadName = MutableLiveData(" ")
    // 시간
    val textFieldTipReadTime = MutableLiveData(" ")
    // 제목
    val textFieldTipReadTitle = MutableLiveData(" ")
    // 내용
    val textFieldTipReadContent = MutableLiveData(" ")
}