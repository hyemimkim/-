package com.capstone.ui

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.system.Os.remove
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.edit
import androidx.databinding.DataBindingUtil
import com.capstone.R
import com.capstone.activity.LoginActivity
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentUserInfoBinding
import com.capstone.firebase.repository.UserRepository
import com.capstone.firebase.service.HomeService
import com.capstone.firebase.service.UserService
import com.capstone.model.UserModel
import com.capstone.viewmodel.UserInfoViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext


class UserInfoFragment (val mainFragment: MainFragment) : Fragment() {

    lateinit var fragmentUserInfoBinding: FragmentUserInfoBinding
    lateinit var shopActivity: ShopActivity


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        fragmentUserInfoBinding = DataBindingUtil.inflate(inflater,R.layout.fragment_user_info,container,false)
        fragmentUserInfoBinding.userInfoViewModel = UserInfoViewModel(this@UserInfoFragment)
        fragmentUserInfoBinding.lifecycleOwner = this
        shopActivity = activity as ShopActivity

        PointReview()

        fragmentUserInfoBinding.userInfoViewModel?.textViewUserNameText?.value = "${shopActivity.userName}님"

        return fragmentUserInfoBinding.root
    }

    // 포인트, 리뷰 평점 가져오기
    fun PointReview() {
        // 서버에서 데이터를 가져온다.
        CoroutineScope(Dispatchers.Main).launch {
            val work1 = async(Dispatchers.IO) {
                UserService.selectUserDataByUserDocumentIdOne(shopActivity.userDocumentID)
            }
            val userModel : UserModel = work1.await()

            // 2. 리뷰 평균 구하기
            val averageReview = withContext(Dispatchers.IO) {
                val reviewSnapshot = Firebase.firestore.collection("ReviewData")
                    .whereEqualTo("reviewBoardName", shopActivity.userName)
                    .get()
                    .await()

                val values = reviewSnapshot.documents.mapNotNull { it.getDouble("reviewValue") }
                if (values.isNotEmpty()) {
                    String.format("%.1f", values.average())
                } else {
                    "0.0"
                }
            }

            fragmentUserInfoBinding.apply {
                userInfoViewModel?.textViewPointText?.value = "${userModel.userPoint}P"
                userInfoViewModel?.textViewReviewText?.value = averageReview

            }

        }
    }

    // 포인트 내역 화면 이동
    fun goPoint(){
        mainFragment.replaceFragment(ShopSubFragmentName.POINT_FRAGMENT, true, true, null)
    }

    // 내가 받은 리뷰 내역 화면 이동
    fun goReview(){
        // mainFragment.replaceFragment(ShopSubFragmentName.REVIEW_FRAGMENT, true, true, null)
    }

    // 위시리스트
    fun wishGo(){
        mainFragment.replaceFragment(ShopSubFragmentName.WISH_FRAGMENT, true, true, null)
    }

    // 내가 쓴 리뷰
    fun profileGo(){
        mainFragment.replaceFragment(ShopSubFragmentName.MY_REVIEW_FRAGMENT, true, true, null)
    }

    // 지역 변경
    fun areaModGo() {
        mainFragment.replaceFragment(ShopSubFragmentName.MODIFY_AREA_FRAGMENT, true, true, null)
    }

    // 작성 글 보기
    fun myWriteGo(){
        mainFragment.replaceFragment(ShopSubFragmentName.USER_WRITING_FRAGMENT, true, true, null)
    }

    // 로그아웃
    fun doLogout() {
        AlertDialog.Builder(shopActivity)
            .setTitle("로그아웃")
            .setMessage("로그아웃하시겠습니까?")
            .setPositiveButton("확인") { dialog, _ ->
                // 확인 눌렀을 때 로그아웃 실행
                val pref = shopActivity.getSharedPreferences("LoginToken", Context.MODE_PRIVATE)
                pref.edit {
                    remove("token")
                }
                val loginActivity = Intent(shopActivity, LoginActivity::class.java)
                startActivity(loginActivity)
                shopActivity.finish()
                dialog.dismiss()
            }
            .setNegativeButton("취소") { dialog, _ ->
                // 취소 눌렀을 때 아무것도 안 함
                dialog.dismiss()
            }
            .show()
    }
}