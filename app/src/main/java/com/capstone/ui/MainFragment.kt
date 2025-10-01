package com.capstone.ui

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.commit
import com.bumptech.glide.Glide
import com.capstone.R
import com.capstone.databinding.FragmentMainBinding
import com.capstone.databinding.NavigationBoardMainHeaderBinding
import com.capstone.util.BoardType
import com.capstone.viewmodel.MainFragmentViewModel
import com.capstone.viewmodel.NavigationBoardMainHeaderViewModel
import com.google.android.material.transition.MaterialSharedAxis
import com.google.firebase.firestore.auth.User

class MainFragment() : Fragment() {
    lateinit var fragmentMainBinding: FragmentMainBinding

    // 현재 Fragment와 다음 Fragment를 담을 변수(애니메이션 이동 때문에...)
    var newFragment: Fragment? = null
    var oldFragment: Fragment? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        fragmentMainBinding = DataBindingUtil.inflate(inflater,R.layout.fragment_main,container,false)
        fragmentMainBinding.mainFragmentViewModel = MainFragmentViewModel(this)
        fragmentMainBinding.lifecycleOwner = this


        settingBottomNavigationView()

        // BackStack 변경 시 하단 네비게이션 visibility 설정
        requireActivity().supportFragmentManager.addOnBackStackChangedListener {
            if (requireActivity().supportFragmentManager.backStackEntryCount == 0) {
                fragmentMainBinding.bottomNavigationView.visibility = View.VISIBLE
            }
        }

        // 앱 초기 실행 시 홈화면으로 설정
        if (savedInstanceState == null) {
            fragmentMainBinding.bottomNavigationView.selectedItemId = R.id.HOME_FRAGMENT
        }




        return fragmentMainBinding.root
    }

    // 하단 네비게이션 설정
    private fun settingBottomNavigationView() {
        fragmentMainBinding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.HOME_FRAGMENT -> {
                    navigateWithoutBackStack(HomeFragment(this))
                    true
                }
                R.id.CHAT_FRAGMENT -> {
                    navigateWithoutBackStack(ChatFragment(this))
                    true
                }
                R.id.TIP_FRAGMENT-> {
                    navigateWithoutBackStack(TipFragment(this))
                    true
                }
                R.id.USER_INFO_FRAGMENT -> {
                    navigateWithoutBackStack(UserInfoFragment(this))
                    true
                }
                else -> false
            }
        }
    }

    // 백스택 없이 프래그먼트 교체
    private fun navigateWithoutBackStack(fragment: Fragment) {
        requireActivity().supportFragmentManager.commit {
            replace(R.id.mainFragmentContainerView, fragment)
        }
    }

    // 백스택에 추가하면서 프래그먼트 교체
    private fun navigateWithBackStack(fragment: Fragment, tag: String) {
        requireActivity().supportFragmentManager.commit {
            replace(R.id.mainFragmentContainerView, fragment)
            addToBackStack(tag) // 백스택에 추가
        }
    }


    // 프래그먼트를 교체하는 함수
    fun replaceFragment(
        fragmentName: ShopSubFragmentName,
        isAddToBackStack: Boolean,
        animate: Boolean,
        dataBundle: Bundle?
    ) {
        // newFragment가 null이 아니라면 oldFragment 변수에 담아준다.
        if (newFragment != null) {
            oldFragment = newFragment
        }

        // 프래그먼트 객체
        newFragment = when (fragmentName) {
            ShopSubFragmentName.HOME_FRAGMENT -> HomeFragment(this)
            ShopSubFragmentName.TIP_FRAGMENT -> TipFragment(this)
            ShopSubFragmentName.CHAT_FRAGMENT -> ChatFragment(this)
            ShopSubFragmentName.USER_INFO_FRAGMENT -> UserInfoFragment(this)
            ShopSubFragmentName.TIP_WRITE_FRAGMENT -> TipWriteFragment(this)
            ShopSubFragmentName.TIP_READ_FRAGMENT -> TipReadFragment(this)
            ShopSubFragmentName.TIP_MODIFY_FRAGMENT -> TipModifyFragment(this)
            ShopSubFragmentName.DON_WRITE_FRAGMENT -> DonWriteFragment(this)
            ShopSubFragmentName.DON_READ_FRAGMENT -> DonReadFragment(this)
            ShopSubFragmentName.DON_MODIFY_FRAGMENT -> DonModifyFragment(this)
            ShopSubFragmentName.SEARCH_FRAGMENT -> SearchFragment(this)
            ShopSubFragmentName.USER_WRITING_FRAGMENT -> UserWritingFragment(this)
            ShopSubFragmentName.WISH_FRAGMENT -> WishFragment(this)
            ShopSubFragmentName.MODIFY_AREA_FRAGMENT -> ModifyAreaFragment(this)
            ShopSubFragmentName.MAP_FRAGMENT -> MapFragment(this)
            ShopSubFragmentName.SEARCH_TIP_FRAGMENT -> SearchTipFragment(this)
            ShopSubFragmentName.CHATTING_FRAGMENT -> ChattingFragment(this)
            ShopSubFragmentName.POINT_FRAGMENT -> PointFragment(this)
            ShopSubFragmentName.REVIEW_WRITE_FRAGMENT -> ReviewWriteFragment(this)
            ShopSubFragmentName.MY_REVIEW_FRAGMENT -> MyReviewFragment(this)
        }

        // bundle 객체가 null이 아니라면
        if (dataBundle != null) {
            newFragment?.arguments = dataBundle
        }

        // **하단 네비게이션 숨기기**
        fragmentMainBinding.bottomNavigationView.visibility = View.GONE

        // 프래그먼트 교체
        requireActivity().supportFragmentManager.commit {

            if (animate) {
                // 만약 이전 프래그먼트가 있다면
                if (oldFragment != null) {
                    oldFragment?.exitTransition =
                        MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ true)
                    oldFragment?.reenterTransition =
                        MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ false)
                }

                newFragment?.exitTransition =
                    MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ true)
                newFragment?.reenterTransition =
                    MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ false)
                newFragment?.enterTransition =
                    MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ true)
                newFragment?.returnTransition =
                    MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ false)
            }

            replace(R.id.mainFragmentContainerView, newFragment!!)
            if (isAddToBackStack) {
                addToBackStack(fragmentName.str)
            }
        }
    }

    // 프래그먼트를 BackStack에서 제거하는 메서드
    fun removeFragment(fragmentName: ShopSubFragmentName) {
        requireActivity().supportFragmentManager.popBackStack(
            fragmentName.str,
            FragmentManager.POP_BACK_STACK_INCLUSIVE
        )
    }

    // 서버에 있는 이미지를 가져와 ImageView에 보여준다.
    fun showServiceImage(imageUri: Uri, imageView: ImageView){
        Glide.with(this@MainFragment).load(imageUri).into(imageView)
    }



}



// 프래그먼트들을 나타내는 값들
enum class ShopSubFragmentName(var number: Int, var str: String) {
    // 메인 화면 (홈)
    HOME_FRAGMENT(1, "HomeFragment"),
    // 채팅 화면
    CHAT_FRAGMENT(2, "ChatFragment"),
    // 팁 게시판 화면
    TIP_FRAGMENT(3, "TipFragment"),
    // 내 정보 화면
    USER_INFO_FRAGMENT(4, "UserInfoFragment"),
    // 팁 작성 화면
    TIP_WRITE_FRAGMENT(5,"TipWriteFragment"),
    // 팁 상세 화면
    TIP_READ_FRAGMENT(6, "TipReadFragment"),
    // 팁 수정 화면
    TIP_MODIFY_FRAGMENT(7, "TipModifyFragment"),
    // 기부 작성 화면
    DON_WRITE_FRAGMENT(8,"DonWriteFragment"),
    // 기부 상세 화면
    DON_READ_FRAGMENT(9,"DonReadFragment"),
    // 기부 수정 화면
    DON_MODIFY_FRAGMENT(10, "DonModifyFragment"),
    // 기부 검색 화면
    SEARCH_FRAGMENT(11, "SearchFragment"),
    // 내가 쓴 글 화면
    USER_WRITING_FRAGMENT(12, "UserWritingFragment"),
    // 위시 화면
    WISH_FRAGMENT(13, "WishFragment"),
    // 지역 수정 화면
    MODIFY_AREA_FRAGMENT(14, "ModifyAreaFragment"),
    // 지도 화면
    MAP_FRAGMENT(15, "MapFragment"),
    // 팁 검색 화면
    SEARCH_TIP_FRAGMENT(16, "SearchTipFragment"),
    // 채팅 상세 화면
    CHATTING_FRAGMENT(17, "ChattingFragment"),
    // 포인트 내역 화면
    POINT_FRAGMENT(18, "PointFragment"),
    // 리뷰 작성 화면
    REVIEW_WRITE_FRAGMENT(19, "ReviewWriteFragment"),
    // 내 리뷰 화면
    MY_REVIEW_FRAGMENT(20, "MyReviewFragment"),
}