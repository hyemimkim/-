package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.MyReviewFragment
import com.capstone.ui.UserWritingFragment
import com.google.android.material.appbar.MaterialToolbar

class MyReviewViewModel (val myReviewFragment : MyReviewFragment) : ViewModel(){

    companion object{
        // toolbarSearch - onNavigationClickSearch
        @JvmStatic
        @BindingAdapter("onNavigationClickSearch")
        fun onNavigationClickSearch(materialToolbar: MaterialToolbar, myReviewFragment : MyReviewFragment){
            materialToolbar.setNavigationOnClickListener {
                // 이전으로 돌아가는 메서드 호출
                myReviewFragment.movePrevFragment()
            }
        }
    }

    // toolbarSearch - navigationIcon
    val toolbarSearchOnNavigationIcon = MutableLiveData<Int>()
}