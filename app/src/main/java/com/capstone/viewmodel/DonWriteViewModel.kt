package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.R
import com.capstone.ui.DonWriteFragment
import com.capstone.util.HomeType
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButtonToggleGroup

class DonWriteViewModel (val donWriteFragment: DonWriteFragment) : ViewModel() {

    val homeCategory = MutableLiveData<String>()
    val editTextBoardWriteTitleText = MutableLiveData("")
    val editTextBoardWritePointText = MutableLiveData("")
    val editTextBoardWriteText = MutableLiveData("")
    val buttonGroupBoardModifyType = MutableLiveData(HomeType.HOME_TYPE_1)

    fun buttonBoardWriteOnClick(){
        donWriteFragment.registerDon()
    }

    companion object {
        @JvmStatic
        @BindingAdapter("onNavigationClickAddProduct")
        fun onNavigationClickAddProduct(
            materialToolbar: MaterialToolbar,
            donWriteFragment: DonWriteFragment
        ) {
            materialToolbar.setNavigationOnClickListener {
                donWriteFragment.moveToManagementFragment()
            }
        }


        // buttonGroupBoardWriteType - onButtonCheckedChange
        @JvmStatic
        @BindingAdapter("onButtonCheckedChangeModify")
        fun onButtonCheckedChangeModify(materialButtonToggleGroup: MaterialButtonToggleGroup, donWriteFragment: DonWriteFragment){
            // 리스너를 설정한다.
            materialButtonToggleGroup.addOnButtonCheckedListener { group, checkedId, isChecked ->
                donWriteFragment.fragmentDonWriteBinding.donWriteViewModel?.buttonGroupBoardModifyType?.apply {
                    if(isChecked){
                        when(checkedId){
                            R.id.buttonHome1 -> {
                                value = HomeType.HOME_TYPE_1
                            }
                            R.id.buttonHome2 -> {
                                value = HomeType.HOME_TYPE_2
                            }
                        }
                    }
                }

            }
        }
    }


}