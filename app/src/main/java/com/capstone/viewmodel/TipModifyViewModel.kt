package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.TipModifyFragment
import com.capstone.ui.TipWriteFragment
import com.google.android.material.appbar.MaterialToolbar

class TipModifyViewModel (val tipModifyFragment : TipModifyFragment) : ViewModel() {

    val editTextBoardWriteTitleText = MutableLiveData("")
    val editTextBoardWriteText = MutableLiveData("")

    fun buttonBoardWriteOnClick(){
        tipModifyFragment.modifyTip()
    }

    companion object {
        // toolbarBoardWrite - onNavigationClickBoardWrite
        @JvmStatic
        @BindingAdapter("onNavigationClickBoardModify")
        fun onNavigationClickBoardModify(
            materialToolbar: MaterialToolbar,
            tipModifyFragment: TipModifyFragment
        ) {
            materialToolbar.setNavigationOnClickListener {
                tipModifyFragment.movePrevFragment()
            }
        }
    }
}