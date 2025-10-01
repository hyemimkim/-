package com.capstone.viewmodel

import android.view.View
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.ConfirmDialogFragment

class ConfirmDialogViewModel(val confirmDialogFragment: ConfirmDialogFragment) : ViewModel() {

    // pickupLocationName - text
    // 제목
    val pickupLocationNameText = MutableLiveData("")

    // pickupLocationDetail - text
    // 내용
    val pickupLocationDetailText = MutableLiveData("")


    // pickupLocationCall - onClick
    // 글 상세 보기
    fun pickupLocationCallOnClick(){
        confirmDialogFragment.buttonCalling()
    }

    // pickupLocationClose - onClick
    // 닫기
    fun pickupLocationCloseOnClick(){
        confirmDialogFragment.buttonClose()
    }
}