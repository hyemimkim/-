package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.TipWriteFragment
import com.google.android.material.appbar.MaterialToolbar

class TipWriteViewModel (val tipWriteFragment : TipWriteFragment) : ViewModel() {

    val editTextBoardWriteTitleText = MutableLiveData("")
    val editTextBoardWriteText = MutableLiveData("")

    fun buttonBoardWriteOnClick(){
        tipWriteFragment.registerTip()
    }

    companion object {
        // toolbarBoardWrite - onNavigationClickBoardWrite
        @JvmStatic
        @BindingAdapter("onNavigationClickBoardWrite")
        fun onNavigationClickBoardWrite(
            materialToolbar: MaterialToolbar,
            tipWriteFragment: TipWriteFragment
        ) {
            materialToolbar.setNavigationOnClickListener {
                tipWriteFragment.movePrevFragment()
            }
        }
    }
}