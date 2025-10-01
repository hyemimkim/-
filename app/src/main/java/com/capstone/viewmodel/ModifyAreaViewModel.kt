package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.DonWriteFragment
import com.capstone.ui.HomeFragment
import com.capstone.ui.ModifyAreaFragment
import com.google.android.material.appbar.MaterialToolbar

class ModifyAreaViewModel (val modifyAreaFragment: ModifyAreaFragment) : ViewModel() {

    fun buttonOnClick() {
        modifyAreaFragment.areaDone()
    }

    val combinedRegionTextView = MutableLiveData("")

    companion object {
        @JvmStatic
        @BindingAdapter("onNavigationClickAddProduct")
        fun onNavigationClickAddProduct(
            materialToolbar: MaterialToolbar,
            modifyAreaFragment: ModifyAreaFragment
        ) {
            materialToolbar.setNavigationOnClickListener {
                modifyAreaFragment.moveToManagementFragment()
            }
        }

    }
}