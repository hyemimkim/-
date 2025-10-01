package com.capstone.ui

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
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
import com.capstone.firebase.service.UserService
import com.capstone.viewmodel.HomeViewModel
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.firestore.FirebaseFirestore

class HomeFragment(val mainFragment:MainFragment) :Fragment() {

    lateinit var fragmentHomeBinding: FragmentHomeBinding
    lateinit var shopActivity: ShopActivity

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        fragmentHomeBinding =
            DataBindingUtil.inflate(
                inflater,
                R.layout.fragment_home,
                container,
                false
            )
        fragmentHomeBinding.homeViewModel =
            HomeViewModel(this@HomeFragment)
        fragmentHomeBinding.lifecycleOwner = this@HomeFragment

        shopActivity = activity as ShopActivity

        // 탭 레이아웃 동작 메서드 호출
        showCategory()
        // 지역 가져오기
        getUserLoc()

        // 툴바 구성
        settingToolbar()


        return fragmentHomeBinding.root
    }

    // 툴바를 구성하는 메서드
    fun settingToolbar(){
        fragmentHomeBinding.apply {
            toolbarHome.setOnMenuItemClickListener {
                when(it.itemId){
                    R.id.item_map ->{
                        // 구글 지도로 이동
                        goMap()
                    }
                }
                true
            }

        }
    }



    // Firestore에서 userLoc 값 가져오기
    private fun getUserLoc() {
        val userDocumentID = shopActivity.userDocumentID  // ShopActivity에서 문서 ID 가져오기
        val db = FirebaseFirestore.getInstance()

        // UserData 컬렉션에서 해당 문서 가져오기
        db.collection("UserData")
            .document(userDocumentID)
            .get()
            .addOnSuccessListener { document ->
                if (document != null) {
                    val userLoc = document.getString("userLoc")
                    if (userLoc != null) {
                        // userLoc 값을 ViewModel의 editTextLocText에 설정
                        fragmentHomeBinding.homeViewModel?.editTextLocText?.value = userLoc
                    }else{
                        fragmentHomeBinding.homeViewModel?.editTextLocText?.value = "선택된 지역이 없습니다"
                    }
                }
            }
            .addOnFailureListener { exception ->
                // 오류 처리
                Log.w("HomeFragment", "Error getting documents: ", exception)
            }
    }

    // 탭 레이아웃 동작 메서드
    fun showCategory() {
        fragmentHomeBinding.apply {

            // ViewPager2 Adapter 설정
            pagerHome.adapter = ViewPagerAdapter(childFragmentManager, lifecycle)

            // TabLayout <-> ViewPager2 상호작용 설정
            TabLayoutMediator(tabLayoutHome, pagerHome) { tab, position ->
                val customView = LayoutInflater.from(requireContext()).inflate(R.layout.customtab_home, null)
                val iconView = customView.findViewById<ImageView>(R.id.imageViewTabIcon)
                val textView = customView.findViewById<TextView>(R.id.textViewTabText)

                // 텍스트와 아이콘 설정
                textView.text = (pagerHome.adapter as ViewPagerAdapter).tabTitles[position]
                // 탭 별 아이콘 설정
                when(position) {
                    0 -> {
                        iconView.setImageResource(R.drawable.apps_24px)
                    }
                    1 -> {
                        iconView.setImageResource(R.drawable.desktop_windows_24px)
                    }
                    2 -> {
                        iconView.setImageResource(R.drawable.palette_24px)
                    }
                    3 -> {
                        iconView.setImageResource(R.drawable.description_24px)
                    }
                    4 -> {
                        iconView.setImageResource(R.drawable.school_24px)
                    }
                    5 -> {
                        iconView.setImageResource(R.drawable.other_houses_24px)
                    }
                    6 -> {
                        iconView.setImageResource(R.drawable.more_horiz_24px)
                    }

                    else -> null
                }
                tab.customView = customView
            }.attach()

            // Tab 클릭 이벤트 처리
            tabLayoutHome.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener{
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    val position = tab?.position ?: 0
                    // Log.d("test100", "누른탭 : $position")
                    // 선택된 탭의 ViewPager로 이동
                    pagerHome.setCurrentItem(position, true)
                }

                override fun onTabUnselected(tab: TabLayout.Tab?) {

                }

                override fun onTabReselected(tab: TabLayout.Tab?) {
                    val position = tab?.position ?: 0
                    // Log.d("test100", "누른탭 : $position")
                    pagerHome.setCurrentItem(position, true)
                }

            })
        }
    }

    // ViewPager2의 Adapter
    inner class ViewPagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
        FragmentStateAdapter(fragmentManager, lifecycle) {

        val tabTitles = listOf(
            "전체","IT", "디자인", "문서작업", "과외/레슨", "생활서비스", "기타"
        )

        override fun getItemCount(): Int {
            return tabTitles.size
        }

        override fun createFragment(position: Int): Fragment {
            return ViewPagerFragment.newInstance(tabTitles[position], mainFragment)
        }
    }

    // 글쓰기 버튼
    fun writeDonGoView(){
        // 글쓰기 화면으로 이동
        mainFragment.replaceFragment(ShopSubFragmentName.DON_WRITE_FRAGMENT, true, true, null)
    }

    // 검색 화면으로 이동 메서드
    fun moveToSearch() {
            mainFragment.replaceFragment(ShopSubFragmentName.SEARCH_FRAGMENT, true, true, null)
    }

    // 지도 아이콘
    fun goMap(){
        mainFragment.replaceFragment(ShopSubFragmentName.MAP_FRAGMENT, true, true, null)
    }
}