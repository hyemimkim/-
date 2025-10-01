package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.SearchFragment
import com.capstone.ui.SearchTipFragment
import com.google.android.material.appbar.MaterialToolbar

data class SearchTipViewModel(val searchTipFragment: SearchTipFragment) : ViewModel() {

    // toolbarSearch - title
    val toolbarSearchTitle = MutableLiveData<String>()
    // toolbarSearch - navigationIcon
    val toolbarSearchOnNavigationIcon = MutableLiveData<Int>()

    // 검색창
    // editTextSearchInput - Text
    val editTextSearchInputText = MutableLiveData("")

    // 검색 결과 상품 수량
    // textViewSearchProductCount - Text
    val textViewSearchResultProductCountText = MutableLiveData("")

    companion object{
        // toolbarSearch - onNavigationClickSearch
        @JvmStatic
        @BindingAdapter("onNavigationClickSearch")
        fun onNavigationClickSearch(materialToolbar: MaterialToolbar, searchTipFragment: SearchTipFragment){
            materialToolbar.setNavigationOnClickListener {
                // 이전으로 돌아가는 메서드 호출
                searchTipFragment.movePrevFragment()
            }
        }
    }

}