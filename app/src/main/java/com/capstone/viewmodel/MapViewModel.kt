package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.MapFragment
import com.google.android.material.appbar.MaterialToolbar


class MapViewModel(val mapFragment: MapFragment) : ViewModel() {


    companion object{

        // toolbarGoogleMap - onNavigationClickGoogleMap
        @JvmStatic
        @BindingAdapter("onNavigationClickGoogleMap")
        fun onNavigationClickGoogleMap(materialToolbar: MaterialToolbar, mapFragment: MapFragment){
            materialToolbar.setNavigationOnClickListener {
                mapFragment.movePrevFragment()
            }
        }
    }
}