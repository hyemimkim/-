package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.TipFragment
import com.google.android.material.appbar.MaterialToolbar

class TipViewModel(val tipFragment: TipFragment) : ViewModel() {
    // toolbarBoardList - title
    val toolbarTipTitle = MutableLiveData("")

    // 검색
    // buttonHomeSearch - onClick
    fun buttonHomeSearchOnClick() {
        tipFragment.moveToSearch()
    }

}