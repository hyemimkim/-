package com.capstone.ui

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentPointBinding
import com.capstone.databinding.FragmentTipBinding
import com.capstone.databinding.RowBoardListBinding
import com.capstone.databinding.RowPointListBinding
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.service.BoardService
import com.capstone.firebase.service.UserService
import com.capstone.model.UserModel
import com.capstone.viewmodel.PointViewModel
import com.capstone.viewmodel.RowPointViewModel
import com.capstone.viewmodel.RowTipViewModel
import com.capstone.viewmodel.TipViewModel
import com.google.android.material.divider.MaterialDividerItemDecoration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PointFragment(val mainFragment: MainFragment) : Fragment() {

    lateinit var fragmentPointBinding: FragmentPointBinding
    lateinit var shopActivity: ShopActivity

    // 메인 RecyclerView를 구성하기 위해 사용할 리스트
    var recyclerViewList = mutableListOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        fragmentPointBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_point, container, false)
        fragmentPointBinding.pointViewModel = PointViewModel(this@PointFragment)
        fragmentPointBinding.lifecycleOwner = this@PointFragment

        shopActivity = activity as ShopActivity

        // RecyclerView 구성을 위한 리스트를 초기화한다.
        recyclerViewList.clear()

        // RecyclerView 초기 visibility 설정
        fragmentPointBinding.textViewHomeEmptyProduct.visibility = View.GONE


        settingToolbar()
        // 메인 RecyclerView 구성 메서드를 호출한다.
        settingMainRecyclerView()
        // 데이터를 가져와 MainRecyclerView를 갱신하는 메서드를 호출한다.
        refreshMainRecyclerView()

        // 이미 리사이클러뷰 목록을 가져온 경우 프로그래스바가 표시되지 않도록 한다.
        if (recyclerViewList.isEmpty()) {
            CoroutineScope(Dispatchers.Main).launch {
                UserService.selectUserPointList(shopActivity.userDocumentID)
            }
        }else{
            fragmentPointBinding.progressViewPagerProduct.visibility = View.GONE
        }


        return fragmentPointBinding.root

    }

    // 툴바 구성 메서드
    fun settingToolbar() {
        fragmentPointBinding.pointViewModel?.apply {
            // 네비게이션 아이콘
            toolbarSearchOnNavigationIcon.value = R.drawable.arrow_back_ios_24px
        }
    }

    // 이전 화면으로 돌아가는 메서드
    fun movePrevFragment() {
        mainFragment.removeFragment(ShopSubFragmentName.POINT_FRAGMENT)
    }

    // 메인 RecyclerView 구성 메서드
    fun settingMainRecyclerView(){
        fragmentPointBinding.apply {
            recyclerViewBoardListMain.adapter = MainRecyclerViewAdapter()
            recyclerViewBoardListMain.layoutManager = LinearLayoutManager(shopActivity)
            val deco = MaterialDividerItemDecoration(shopActivity, MaterialDividerItemDecoration.VERTICAL).apply {
                dividerColor = ContextCompat.getColor(shopActivity, R.color.gray100)
            }
            recyclerViewBoardListMain.addItemDecoration(deco)
        }
    }


    // 데이터를 가져와 MainRecyclerView를 갱신하는 메서드
    fun refreshMainRecyclerView(){
        CoroutineScope(Dispatchers.Main).launch {

            // 프로그레스바 표시
            fragmentPointBinding.progressViewPagerProduct.visibility = View.VISIBLE
            fragmentPointBinding.recyclerViewBoardListMain.visibility = View.GONE


            val work1 = async(Dispatchers.IO){
                UserService.selectUserPointList(shopActivity.userDocumentID)
            }.await()

            recyclerViewList.clear()
            recyclerViewList.addAll(work1)


            fragmentPointBinding.recyclerViewBoardListMain.adapter?.notifyDataSetChanged()

            // 검색에 결과가 없으면
            if (recyclerViewList.isEmpty()) {
                // 메시지를 표시
                fragmentPointBinding.textViewHomeEmptyProduct.visibility = View.VISIBLE
            } else {
                // 결과가 있으면 리사이클러뷰 표시
                fragmentPointBinding.textViewHomeEmptyProduct.visibility = View.GONE
            }

            // 모든 이미지 로드가 완료된 후 ProgressBar 숨김
            fragmentPointBinding.progressViewPagerProduct.visibility = View.GONE
            fragmentPointBinding.recyclerViewBoardListMain.visibility = View.VISIBLE
        }
    }



    // 메인 RecyclerView의 어뎁터
    inner class MainRecyclerViewAdapter : RecyclerView.Adapter<MainRecyclerViewAdapter.MainViewHolder>(){
        inner class MainViewHolder(val rowPointListBinding: RowPointListBinding) : RecyclerView.ViewHolder(rowPointListBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainViewHolder {
            val rowPointListBinding = DataBindingUtil.inflate<RowPointListBinding>(layoutInflater, R.layout.row_point_list, parent, false)
            rowPointListBinding.rowPointViewModel = RowPointViewModel(this@PointFragment)
            rowPointListBinding.lifecycleOwner = this@PointFragment

            val mainViewHolder = MainViewHolder(rowPointListBinding)


            return mainViewHolder
        }

        override fun getItemCount(): Int {

            if (recyclerViewList.isEmpty()) {
                fragmentPointBinding.apply {
                    textViewHomeEmptyProduct.text = "포인트 거래 내역이 없습니다.\uD83D\uDE22"
                }
            }

            return recyclerViewList.size
        }

        override fun onBindViewHolder(holder: MainViewHolder, position: Int) {
            holder.rowPointListBinding.rowPointViewModel?.textViewRowTipTitleText?.value = recyclerViewList[position]
        }
    }


}