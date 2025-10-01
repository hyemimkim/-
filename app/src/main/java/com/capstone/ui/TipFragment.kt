package com.capstone.ui

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentTipBinding
import com.capstone.databinding.RowBoardListBinding
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.service.BoardService
import com.capstone.firebase.service.HomeService
import com.capstone.util.BoardType
import com.capstone.viewmodel.RowTipViewModel
import com.capstone.viewmodel.TipViewModel
import com.google.android.material.divider.MaterialDividerItemDecoration
import com.google.android.material.search.SearchView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class TipFragment(val mainFragment: MainFragment) : Fragment() {

    lateinit var fragmentTipBinding: FragmentTipBinding
    lateinit var shopActivity: ShopActivity


    // 메인 RecyclerView를 구성하기 위해 사용할 리스트
    var recyclerViewList = mutableListOf<BoardModel>()


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        fragmentTipBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_tip, container, false)
        fragmentTipBinding.tipViewModel = TipViewModel(this@TipFragment)
        fragmentTipBinding.lifecycleOwner = this@TipFragment

        shopActivity = activity as ShopActivity

        // RecyclerView 구성을 위한 리스트를 초기화한다.
        recyclerViewList.clear()

        // RecyclerView 초기 visibility 설정
        fragmentTipBinding.textViewHomeEmptyProduct.visibility = View.GONE


        // 툴바를 구성하는 메서드
        settingToolbar()
        // 메인 RecyclerView 구성 메서드를 호출한다.
        settingMainRecyclerView()
        // 데이터를 가져와 MainRecyclerView를 갱신하는 메서드를 호출한다.
        refreshMainRecyclerView()

        // 이미 리사이클러뷰 목록을 가져온 경우 프로그래스바가 표시되지 않도록 한다.
        if (recyclerViewList.isEmpty()) {
            CoroutineScope(Dispatchers.Main).launch {
                BoardService.gettingBoardList()
            }
        }else{
            fragmentTipBinding.progressViewPagerProduct.visibility = View.GONE
        }


        return fragmentTipBinding.root
    }

    // 검색 화면으로 이동 메서드
    fun moveToSearch() {
        mainFragment.replaceFragment(ShopSubFragmentName.SEARCH_TIP_FRAGMENT, true, true, null)
    }

    // 툴바를 구성하는 메서드
    fun settingToolbar(){
        fragmentTipBinding.apply {
            toolbarBoardList.setOnMenuItemClickListener {
                when(it.itemId){
                    R.id.menuItemBoardListAdd ->{
                        // 팁 작성 화면으로 이동한다.
                        mainFragment.replaceFragment(ShopSubFragmentName.TIP_WRITE_FRAGMENT, true, true, null)

                    }
                }
                true
            }

        }
    }


    // 메인 RecyclerView 구성 메서드
    fun settingMainRecyclerView(){
        fragmentTipBinding.apply {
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
            fragmentTipBinding.progressViewPagerProduct.visibility = View.VISIBLE
            fragmentTipBinding.recyclerViewBoardListMain.visibility = View.GONE


            val work1 = async(Dispatchers.IO){
                BoardService.gettingBoardList()
            }

            Log.d("test", "BoardModel data: ${work1.await()}")
            recyclerViewList.clear()
            recyclerViewList = work1.await()


            fragmentTipBinding.recyclerViewBoardListMain.adapter?.notifyDataSetChanged()

            // 검색에 결과가 없으면
            if (recyclerViewList.isEmpty()) {
                // 메시지를 표시
                fragmentTipBinding.textViewHomeEmptyProduct.visibility = View.VISIBLE
            } else {
                // 결과가 있으면 리사이클러뷰 표시
                fragmentTipBinding.textViewHomeEmptyProduct.visibility = View.GONE
            }

            // 모든 이미지 로드가 완료된 후 ProgressBar 숨김
            fragmentTipBinding.progressViewPagerProduct.visibility = View.GONE
            fragmentTipBinding.recyclerViewBoardListMain.visibility = View.VISIBLE
        }
    }



    // 메인 RecyclerView의 어뎁터
    inner class MainRecyclerViewAdapter : RecyclerView.Adapter<MainRecyclerViewAdapter.MainViewHolder>(){
        inner class MainViewHolder(val rowBoardListBinding: RowBoardListBinding) : RecyclerView.ViewHolder(rowBoardListBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainViewHolder {
            val rowBoardListBinding = DataBindingUtil.inflate<RowBoardListBinding>(layoutInflater, R.layout.row_board_list, parent, false)
            rowBoardListBinding.rowTipViewModel = RowTipViewModel(this@TipFragment)
            rowBoardListBinding.lifecycleOwner = this@TipFragment

            val mainViewHolder = MainViewHolder(rowBoardListBinding)

            rowBoardListBinding.root.setOnClickListener {
                // 사용자가 누른 항목의 게시글 문서 번호를 담아서 전달한다.
                val dataBundle = Bundle()
                dataBundle.putString("boardDocumentId", recyclerViewList[mainViewHolder.adapterPosition].boardDocumentId)
                mainFragment.replaceFragment(ShopSubFragmentName.TIP_READ_FRAGMENT, true, true, dataBundle)
            }

            return mainViewHolder
        }

        override fun getItemCount(): Int {

            if (recyclerViewList.isEmpty()) {
                fragmentTipBinding.apply {
                    textViewHomeEmptyProduct?.text = "작성글이 없습니다.\uD83D\uDE22"
                }
            }

            return recyclerViewList.size
        }


        override fun onBindViewHolder(holder: MainViewHolder, position: Int) {
            holder.rowBoardListBinding.rowTipViewModel?.textViewRowTipTitleText?.value = recyclerViewList[position].boardTitle
            holder.rowBoardListBinding.rowTipViewModel?.textViewRowTipNameText?.value = recyclerViewList[position].boardWriterNickName

            // 썸네일 이미지
            val imageUrl = recyclerViewList[position].boardMainImage // 현재 항목의 이미지 URL

            CoroutineScope(Dispatchers.Main).launch {
                try {
                    val imageUrl = withContext(Dispatchers.IO) {
                        BoardService.gettingImage(imageUrl)
                    }

                    // Glide로 이미지 로드
                    Glide.with(holder.rowBoardListBinding.root.context)
                        .load(imageUrl)
                        .placeholder(R.drawable.home_24px)
                        .error(R.drawable.home_24px)
                        .into(holder.rowBoardListBinding.imageViewRowBoardImage)


                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

}