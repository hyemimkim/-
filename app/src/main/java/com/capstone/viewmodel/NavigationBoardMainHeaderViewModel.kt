package com.capstone.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.MainFragment

class NavigationBoardMainHeaderViewModel(val boardMainFragment: MainFragment) : ViewModel() {
    // textViewNavigationBoardMainHeaderNickName - text
    val textViewNavigationBoardMainHeaderNickNameText = MutableLiveData("")
}