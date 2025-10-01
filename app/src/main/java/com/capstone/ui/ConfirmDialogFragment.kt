package com.capstone.ui

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentConfirmDialogBinding
import com.capstone.viewmodel.ConfirmDialogViewModel


class ConfirmDialogFragment(
    private val title: String?,
    private val content: String?,
    private val homeDocumentId: String,
    val mainFragment: MainFragment
) : DialogFragment() {

    private lateinit var fragmentConfirmDialogBinding: FragmentConfirmDialogBinding
    lateinit var shopActivity: ShopActivity


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        // 데이터 바인딩 설정
        fragmentConfirmDialogBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_confirm_dialog, container, false)
        fragmentConfirmDialogBinding.confirmDialogViewModel = ConfirmDialogViewModel(this@ConfirmDialogFragment)
        fragmentConfirmDialogBinding.lifecycleOwner = this

        shopActivity = activity as ShopActivity

        // 다이얼로그 배경을 투명하게 설정
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // 데이터 바인딩을 통해 뷰와 데이터 연결
        fragmentConfirmDialogBinding.confirmDialogViewModel?.apply {

            pickupLocationNameText.value = title

            pickupLocationDetailText.value = content


        }

        return fragmentConfirmDialogBinding.root
    }

    // 다이얼로그 닫기 버튼 메서드
    fun buttonClose(){
        dismiss()
    }

    // 글 상세 보기 이동 메서드
    fun buttonCalling() {
        buttonClose()
        val dataBundle = Bundle()
        dataBundle.putString("homeDocumentId", homeDocumentId)
        mainFragment.replaceFragment(ShopSubFragmentName.DON_READ_FRAGMENT, true, true, dataBundle)
    }


}