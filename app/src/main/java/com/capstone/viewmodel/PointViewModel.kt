package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.PointFragment
import com.capstone.ui.SearchTipFragment
import com.google.android.material.appbar.MaterialToolbar

class PointViewModel(val pointFragment: PointFragment) : ViewModel() {

    // toolbarSearch - navigationIcon
    val toolbarSearchOnNavigationIcon = MutableLiveData<Int>()

    companion object{
        // toolbarSearch - onNavigationClickSearch
        @JvmStatic
        @BindingAdapter("onNavigationClickSearch")
        fun onNavigationClickSearch(materialToolbar: MaterialToolbar, pointFragment: PointFragment){
            materialToolbar.setNavigationOnClickListener {
                // 이전으로 돌아가는 메서드 호출
                pointFragment.movePrevFragment()
            }
        }
    }
}