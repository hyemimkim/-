package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.SearchFragment
import com.capstone.ui.WishFragment
import com.google.android.material.appbar.MaterialToolbar


class WishViewModel(val wishFragment: WishFragment): ViewModel() {

    //textViewWishListCount
    val textViewWishListCountText = MutableLiveData("")

    //textViewEmptyWishList1
    val textViewEmptyWishListText = MutableLiveData("찜 아이콘을 눌러\n찜 목록을 추가해보세요.")

    // toolbarSearch - navigationIcon
    val toolbarSearchOnNavigationIcon = MutableLiveData<Int>()

    companion object{
        // toolbarSearch - onNavigationClickSearch
        @JvmStatic
        @BindingAdapter("onNavigationClickSearch")
        fun onNavigationClickSearch(materialToolbar: MaterialToolbar, wishFragment: WishFragment){
            materialToolbar.setNavigationOnClickListener {
                // 이전으로 돌아가는 메서드 호출
                wishFragment.movePrevFragment()
            }
        }
    }


}