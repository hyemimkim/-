package com.capstone.viewmodel

import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.TipFragment

class RowTipViewModel(val fragment: Fragment) : ViewModel(){
    // textViewRowBoardListTitle - text
    val textViewRowTipTitleText = MutableLiveData("")
    // textViewRowBoardListNickName - text
    val textViewRowTipNameText = MutableLiveData("")
}