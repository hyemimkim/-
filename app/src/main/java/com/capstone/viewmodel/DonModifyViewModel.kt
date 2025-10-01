package com.capstone.viewmodel

import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.R
import com.capstone.ui.DonModifyFragment
import com.capstone.ui.DonWriteFragment
import com.capstone.util.HomeType
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButtonToggleGroup


class DonModifyViewModel (val donModifyFragment: DonModifyFragment) : ViewModel() {

    val homeCategory = MutableLiveData<String>()
    val editTextBoardWriteTitleText = MutableLiveData("")
    val editTextBoardWritePointText = MutableLiveData("")
    val editTextBoardWriteText = MutableLiveData("")
    val buttonGroupBoardModifyType = MutableLiveData(HomeType.HOME_TYPE_1)

    init{
        //  buttonGroupBoardModifyType의 감시자
        buttonGroupBoardModifyType.observe(donModifyFragment){
            // 게시판 종류에 따라서 버튼을 선택해준다.
            val buttonId = when(it){
                HomeType.HOME_TYPE_1-> R.id.buttonHome1
                HomeType.HOME_TYPE_2 -> R.id.buttonHome2
            }
            // 버튼의 id 값을 설정한다.
            donModifyFragment.fragmentDonModifyBinding.buttonGroupBoardModifyType.check(buttonId)
        }
    }

    fun buttonBoardWriteOnClick(){
        donModifyFragment.modifyDon()
    }

    companion object {
        @JvmStatic
        @BindingAdapter("onNavigationClickAddProduct")
        fun onNavigationClickAddProduct(
            materialToolbar: MaterialToolbar,
            donModifyFragment: DonModifyFragment
        ) {
            materialToolbar.setNavigationOnClickListener {
                donModifyFragment.moveToManagementFragment()
            }
        }


        // buttonGroupBoardWriteType - onButtonCheckedChange
        @JvmStatic
        @BindingAdapter("onButtonCheckedChangeModify")
        fun onButtonCheckedChangeModify(materialButtonToggleGroup: MaterialButtonToggleGroup, donModifyFragment: DonModifyFragment){
            // 리스너를 설정한다.
            materialButtonToggleGroup.addOnButtonCheckedListener { group, checkedId, isChecked ->
                donModifyFragment.fragmentDonModifyBinding.donModifyViewModel?.buttonGroupBoardModifyType?.apply {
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