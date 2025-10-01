package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.HomeFragment
import com.capstone.ui.UserWritingFragment
import com.capstone.ui.WishFragment
import com.google.android.material.appbar.MaterialToolbar


class UserWritingViewModel(val userWritingFragment: UserWritingFragment) : ViewModel() {

    companion object{
        // toolbarSearch - onNavigationClickSearch
        @JvmStatic
        @BindingAdapter("onNavigationClickSearch")
        fun onNavigationClickSearch(materialToolbar: MaterialToolbar, userWritingFragment: UserWritingFragment){
            materialToolbar.setNavigationOnClickListener {
                // 이전으로 돌아가는 메서드 호출
                userWritingFragment.movePrevFragment()
            }
        }
    }

    // toolbarSearch - navigationIcon
    val toolbarSearchOnNavigationIcon = MutableLiveData<Int>()
}