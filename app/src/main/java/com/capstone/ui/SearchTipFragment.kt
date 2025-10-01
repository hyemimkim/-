package com.capstone.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import com.capstone.databinding.FragmentSearchBinding
import com.capstone.databinding.FragmentSearchTipBinding
import com.capstone.databinding.RowBoardListBinding
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.service.BoardService
import com.capstone.viewmodel.RowTipViewModel
import com.capstone.viewmodel.SearchTipViewModel
import com.capstone.viewmodel.SearchViewModel
import com.google.android.material.divider.MaterialDividerItemDecoration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SearchTipFragment (val mainFragment: MainFragment): Fragment() {

    lateinit var fragmentSearchTipBinding: FragmentSearchTipBinding
    lateinit var shopActivity: ShopActivity

    // 검색어를 담을 변수
    var searchKeyword = ""
    // 검색 RecyclerView를 구성하기 위해 사용할 리스트
    var recyclerViewSearchList = mutableListOf<BoardModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        fragmentSearchTipBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_search_tip, container, false)
        fragmentSearchTipBinding.searchTipViewModel =
            SearchTipViewModel(this@SearchTipFragment)
        fragmentSearchTipBinding.lifecycleOwner = this@SearchTipFragment

        shopActivity = activity as ShopActivity

        // RecyclerView 초기 visibility 설정
        fragmentSearchTipBinding.searchViewBoardList.visibility = View.GONE

        // RecyclerView 구성을 위한 리스트를 초기화한다.
        recyclerViewSearchList.clear()

        // 키보드 활성화 및 포커스 처리
        fragmentSearchTipBinding.editTextSearchInput.post {
            shopActivity.showSoftInput(fragmentSearchTipBinding.editTextSearchInput)
        }

        // 툴바 구성 메서드 호출
        settingToolbar()
        // 검색 설정 메서드 호출
        settingSearchView()
        // Search RecyclerView 설정 메서드 호출
        settingResultRecyclerView()
        // 검색 결과 갱신 메서드 호출
        refreshSearchRecyclerView()

        return fragmentSearchTipBinding.root

    }

    // 검색 결과 RecyclerView 구성 메서드
    fun settingResultRecyclerView(){
        fragmentSearchTipBinding.apply {
            searchViewBoardList.adapter = ResultRecyclerViewAdapter()
            searchViewBoardList.layoutManager = LinearLayoutManager(shopActivity)
            val deco = MaterialDividerItemDecoration(shopActivity, MaterialDividerItemDecoration.VERTICAL).apply {
                dividerColor = ContextCompat.getColor(shopActivity, R.color.gray100)
            }
            searchViewBoardList.addItemDecoration(deco)
        }
    }

    // 검색결과 RecyclerView의 어뎁터
    inner class ResultRecyclerViewAdapter : RecyclerView.Adapter<ResultRecyclerViewAdapter.ResultViewHolder>(){
        inner class ResultViewHolder(val rowBoardListBinding: RowBoardListBinding) : RecyclerView.ViewHolder(rowBoardListBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResultViewHolder {
            val rowBoardListBinding = DataBindingUtil.inflate<RowBoardListBinding>(layoutInflater, R.layout.row_board_list, parent, false)
            rowBoardListBinding.rowTipViewModel = RowTipViewModel(this@SearchTipFragment)
            rowBoardListBinding.lifecycleOwner = this@SearchTipFragment

            val resultViewHolder = ResultViewHolder(rowBoardListBinding)

            rowBoardListBinding.root.setOnClickListener {
                // 사용자가 누른 항목의 게시글 문서 번호를 담아서 전달한다.
                val dataBundle = Bundle()
                dataBundle.putString("boardDocumentId", recyclerViewSearchList[resultViewHolder.adapterPosition].boardDocumentId)
                mainFragment.replaceFragment(ShopSubFragmentName.TIP_READ_FRAGMENT, true, true, dataBundle)
            }

            return resultViewHolder
        }

        override fun getItemCount(): Int {
            if (recyclerViewSearchList.size > 0) {
                fragmentSearchTipBinding.apply {
                    textViewSearchEmptyProduct?.text = "일치하는 글이 없습니다.\uD83D\uDE22"
                }
            }
            return recyclerViewSearchList.size

            //return 0
        }

        override fun onBindViewHolder(holder: ResultViewHolder, position: Int) {
            holder.rowBoardListBinding.rowTipViewModel?.textViewRowTipTitleText?.value = recyclerViewSearchList[position].boardTitle
            holder.rowBoardListBinding.rowTipViewModel?.textViewRowTipNameText?.value = recyclerViewSearchList[position].boardWriterNickName

            // 썸네일 이미지
            val imageUrl = recyclerViewSearchList[position].boardMainImage // 현재 항목의 이미지 URL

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

    // 툴바 구성 메서드
    fun settingToolbar() {
        fragmentSearchTipBinding.searchTipViewModel?.apply {
            // 타이틀
            toolbarSearchTitle.value = "검색하기"
            // 네비게이션 아이콘
            toolbarSearchOnNavigationIcon.value = R.drawable.arrow_back_ios_24px
        }
    }

    // 이전 화면으로 돌아가는 메서드
    fun movePrevFragment() {
        mainFragment.removeFragment(ShopSubFragmentName.SEARCH_TIP_FRAGMENT)
    }

    // 검색 설정 메서드
    fun settingSearchView() {
        fragmentSearchTipBinding.apply {
            editTextSearchInput.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    // 실시간 검색어 갱신
                    searchKeyword = s?.toString()?.trim() ?: ""

                    // 로그로 검색어 출력
                    //Log.d("test100", "실시간 입력된 검색어: $searchKeyword")

                    // 검색 결과 갱신
                    refreshSearchRecyclerView()
                }

                override fun afterTextChanged(s: Editable?) {}
            })

            // 사용자가 완료 눌렀을 떄 키보드 숨기기
            editTextSearchInput.setOnEditorActionListener { _, actionId, _ ->
                if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH ||
                    actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                    shopActivity.hideSoftInput()
                    true
                } else {
                    false
                }
            }
        }
    }

    // 검색 결과를 가져와 RecyclerView를 갱신하는 메서드
    fun refreshSearchRecyclerView(){
        fragmentSearchTipBinding.apply {
            // 검색어
            // val keyword = searchViewBoardList.editText.text.toString()
            // 데이터를 가져온다.
            CoroutineScope(Dispatchers.Main).launch {
                val work1 = async(Dispatchers.IO) {
                    BoardService.gettingBoardSearchList(searchKeyword)
                }
                val productList = work1.await()

                recyclerViewSearchList.clear()

                recyclerViewSearchList.addAll(productList.filter {
                    it.boardTitle.contains(searchKeyword, ignoreCase = true) ||
                            it.boardText.contains(searchKeyword, ignoreCase = true)
                })


                // 검색 결과에 맞는 RecyclerView의 어댑터를 갱신
                fragmentSearchTipBinding.searchViewBoardList.adapter?.notifyDataSetChanged()

                // 검색에 결과가 없으면
                if (recyclerViewSearchList.isEmpty()) {
                    // 메시지를 표시
                    fragmentSearchTipBinding.textViewSearchEmptyProduct.visibility = View.VISIBLE
                    fragmentSearchTipBinding.searchViewBoardList.visibility = View.GONE
                    fragmentSearchTipBinding.textViewSearchResultProductCount.visibility = View.GONE


                } else {
                    // 결과가 있으면 리사이클러뷰 표시
                    fragmentSearchTipBinding.textViewSearchEmptyProduct.visibility = View.GONE
                    fragmentSearchTipBinding.searchViewBoardList.visibility = View.VISIBLE
                    fragmentSearchTipBinding.textViewSearchResultProductCount.visibility =
                        View.VISIBLE

                }

                // 모든 이미지 로드가 완료된 후 ProgressBar 숨김
                fragmentSearchTipBinding.progressSearchProduct.visibility = View.GONE
                fragmentSearchTipBinding.searchViewBoardList.visibility = View.VISIBLE

                // 검색 결과 개수 업데이트
                fragmentSearchTipBinding.searchTipViewModel?.textViewSearchResultProductCountText?.value =
                    "총 ${recyclerViewSearchList.size} 개"
            }
        }
    }


}