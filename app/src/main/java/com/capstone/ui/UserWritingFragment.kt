package com.capstone.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentHomeBinding
import com.capstone.databinding.FragmentUserWritingBinding
import com.capstone.viewmodel.HomeViewModel
import com.capstone.viewmodel.UserWritingViewModel
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class UserWritingFragment (val mainFragment: MainFragment): Fragment() {

    lateinit var fragmentUserWritingBinding: FragmentUserWritingBinding
    lateinit var shopActivity: ShopActivity


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        fragmentUserWritingBinding =
            DataBindingUtil.inflate(
                inflater,
                R.layout.fragment_user_writing,
                container,
                false
            )
        fragmentUserWritingBinding.userWritingViewModel =
            UserWritingViewModel(this@UserWritingFragment)
        fragmentUserWritingBinding.lifecycleOwner = this@UserWritingFragment

        shopActivity = activity as ShopActivity

        // 탭 레이아웃 동작 메서드 호출
        showCategory()
        settingToolbar()

        return fragmentUserWritingBinding.root
    }

    // 툴바 구성 메서드
    fun settingToolbar() {
        fragmentUserWritingBinding.userWritingViewModel?.apply {
            // 네비게이션 아이콘
            toolbarSearchOnNavigationIcon.value = R.drawable.arrow_back_ios_24px
        }
    }

    // 이전 화면으로 돌아가는 메서드
    fun movePrevFragment() {
        mainFragment.removeFragment(ShopSubFragmentName.USER_WRITING_FRAGMENT)
    }


    // 탭 레이아웃 동작 메서드
    fun showCategory() {
        fragmentUserWritingBinding.apply {

            // ViewPager2 Adapter 설정
            pagerMy.adapter = ViewPagerAdapter(childFragmentManager, lifecycle)

            // TabLayout <-> ViewPager2 상호작용 설정
            TabLayoutMediator(tabLayoutHome, pagerMy) { tab, position ->
                val customView = LayoutInflater.from(requireContext()).inflate(R.layout.customtab_my, null)
                val textView = customView.findViewById<TextView>(R.id.textViewTabText)

                // 텍스트와 아이콘 설정
                textView.text = (pagerMy.adapter as ViewPagerAdapter).tabTitles[position]

                tab.customView = customView
            }.attach()

            // Tab 클릭 이벤트 처리
            tabLayoutHome.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener{
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    val position = tab?.position ?: 0
                    // Log.d("test100", "누른탭 : $position")
                    // 선택된 탭의 ViewPager로 이동
                    pagerMy.setCurrentItem(position, true)
                }

                override fun onTabUnselected(tab: TabLayout.Tab?) {

                }

                override fun onTabReselected(tab: TabLayout.Tab?) {
                    val position = tab?.position ?: 0
                    // Log.d("test100", "누른탭 : $position")
                    pagerMy.setCurrentItem(position, true)
                }

            })
        }
    }

    // ViewPager2의 Adapter
    inner class ViewPagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
        FragmentStateAdapter(fragmentManager, lifecycle) {

        val tabTitles = listOf(
            "기부 게시판", "팁 게시판"
        )

        override fun getItemCount(): Int {
            return tabTitles.size
        }

        override fun createFragment(position: Int): Fragment {
            return MyViewPagerFragment.newInstance(tabTitles[position], mainFragment)
        }
    }

}