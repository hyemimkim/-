package com.capstone.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.HomeFragment


data class HomeViewModel(val homeFragment: HomeFragment) : ViewModel() {

    // 글 쓰기
    fun buttonDonWriteGoOnClick(){
        homeFragment.writeDonGoView()
    }

    // 검색
    // buttonHomeSearch - onClick
    fun buttonHomeSearchOnClick() {
        homeFragment.moveToSearch()
    }

    val editTextLocText = MutableLiveData("")
}