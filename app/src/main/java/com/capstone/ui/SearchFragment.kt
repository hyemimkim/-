package com.capstone.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentSearchBinding
import com.capstone.databinding.RowSearchListBinding
import com.capstone.firebase.model.HomeModel
import com.capstone.firebase.service.HomeService
import com.capstone.ui.ViewPagerFragment.HomeRecyclerViewAdapter.HomeViewHolder
import com.capstone.util.HomeCategory
import com.capstone.viewmodel.RowSearchListViewModel
import com.capstone.viewmodel.SearchViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SearchFragment(val mainFragment: MainFragment) : Fragment() {

    lateinit var fragmentSearchBinding: FragmentSearchBinding
    lateinit var shopActivity: ShopActivity


    // 검색 RecyclerView를 구성하기 위해 사용할 리스트
    private var recyclerViewSearchList = mutableListOf<HomeModel>()


    // 검색어를 담을 변수
    private var searchKeyword = ""

    private lateinit var homeCategory: HomeCategory


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {


        fragmentSearchBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_search, container, false)
        fragmentSearchBinding.searchViewModel =
            SearchViewModel(this@SearchFragment)
        fragmentSearchBinding.lifecycleOwner = this@SearchFragment

        shopActivity = activity as ShopActivity

        // RecyclerView 초기 visibility 설정
        fragmentSearchBinding.recyclerViewSearch.visibility = View.GONE

        // RecyclerView 구성을 위한 리스트를 초기화한다.
        recyclerViewSearchList.clear()

        // 키보드 활성화 및 포커스 처리
        fragmentSearchBinding.editTextSearchInput.post {
            shopActivity.showSoftInput(fragmentSearchBinding.editTextSearchInput)
        }

        // 툴바 구성 메서드 호출
        settingToolbar()
        // 검색 설정 메서드 호출
        settingSearchView()
        // Search RecyclerView 설정 메서드 호출
        settingSearchRecyclerView()
        // 검색 결과 갱신 메서드 호출
        refreshSearchRecyclerView()

        return fragmentSearchBinding.root
    }

    // 툴바 구성 메서드
    fun settingToolbar() {
        fragmentSearchBinding.searchViewModel?.apply {
            // 타이틀
            toolbarSearchTitle.value = "검색하기"
            // 네비게이션 아이콘
            toolbarSearchOnNavigationIcon.value = R.drawable.arrow_back_ios_24px
        }
    }

    // 이전 화면으로 돌아가는 메서드
    fun movePrevFragment() {
        mainFragment.removeFragment(ShopSubFragmentName.SEARCH_FRAGMENT)
    }

    // 검색 설정 메서드
    fun settingSearchView() {
        fragmentSearchBinding.apply {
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


    // 검색 RecyclerView 구성 메서드
    fun settingSearchRecyclerView() {
        fragmentSearchBinding.apply {
            recyclerViewSearch.layoutManager = GridLayoutManager(requireContext(), 1)
            recyclerViewSearch.adapter = SearchRecyclerViewAdapter()
        }
    }

    // 검색 RecyclerView의 어뎁터
    inner class SearchRecyclerViewAdapter :
        RecyclerView.Adapter<SearchRecyclerViewAdapter.SearchViewHolder>() {
        inner class SearchViewHolder(val rowSearchListBinding: RowSearchListBinding) :
            RecyclerView.ViewHolder(rowSearchListBinding.root) {

        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
            val rowSearchListBinding = DataBindingUtil.inflate<RowSearchListBinding>(
                layoutInflater,
                R.layout.row_search_list,
                parent,
                false
            )
            rowSearchListBinding.rowSearchListViewModel =
                RowSearchListViewModel(this@SearchFragment)
            rowSearchListBinding.lifecycleOwner = this@SearchFragment

            val searchViewHolder = SearchViewHolder(rowSearchListBinding)

            // 리사이클러뷰 항목 클릭시 상세 거래 완료 내역 보기 화면으로 이동
            rowSearchListBinding.root.setOnClickListener {
                // 사용자가 누른 항목의 게시글 문서 번호를 담아서 전달
                val dataBundle = Bundle()
                dataBundle.putString("homeDocumentId", recyclerViewSearchList[searchViewHolder.adapterPosition].homeDocumentId)

                mainFragment.replaceFragment(ShopSubFragmentName.DON_READ_FRAGMENT, true, true, dataBundle)
            }



            return searchViewHolder
        }

        override fun getItemCount(): Int {
            if (recyclerViewSearchList.size > 0) {
                fragmentSearchBinding.apply {
                    textViewSearchEmptyProduct?.text = "일치하는 글이 없습니다.\uD83D\uDE22"
                }
            }
            return recyclerViewSearchList.size

            //return 0
        }

        override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {

            // 제목
            holder.rowSearchListBinding.rowSearchListViewModel?.textViewSearchProductNameText?.value =
                recyclerViewSearchList[position].homeTitle

            // 리뷰 평점
            holder.rowSearchListBinding.rowSearchListViewModel?.textViewSearchProductReviewText?.value =
                recyclerViewSearchList[position].homeRating.toString()


            // 썸네일 이미지
            val imageUrl = recyclerViewSearchList[position].homeMainImage // 현재 항목의 이미지 URL

            CoroutineScope(Dispatchers.Main).launch {
                try {
                    val imageUrl = withContext(Dispatchers.IO) {
                        HomeService.gettingImage(imageUrl)
                    }

                    // Glide로 이미지 로드
                    Glide.with(holder.rowSearchListBinding.root.context)
                        .load(imageUrl)
                        .placeholder(R.drawable.home_24px)
                        .error(R.drawable.home_24px)
                        .into(holder.rowSearchListBinding.imageViewSearchProduct)


                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // 포인트
            holder.rowSearchListBinding.rowSearchListViewModel?.textViewSearchProductPriceText?.value =
                "${recyclerViewSearchList[position].homePrice}P"


        }
    }

    // 검색 결과를 가져와 RecyclerView를 갱신하는 메서드
    fun refreshSearchRecyclerView() {
        CoroutineScope(Dispatchers.Main).launch {
            // 프로그레스바 표시
            fragmentSearchBinding.progressSearchProduct.visibility = View.VISIBLE
            fragmentSearchBinding.recyclerViewSearch.visibility = View.GONE

            val work1 = async(Dispatchers.IO){
                HomeService.gettingProductList(HomeCategory.HOME_CATEGORY_DEFAULT, shopActivity.userDocumentID)
            }
            val productList = work1.await()
            // 검색 출력 사이즈 확인 로그
            // Log.d("test100", "검색된 상품 개수 : ${productList.size}")

            recyclerViewSearchList.clear()
            // recyclerViewSearchList.addAll((productList.filter { it.homeTitle.contains(searchKeyword, ignoreCase = true) }))
            recyclerViewSearchList.addAll(productList.filter {
                it.homeTitle.contains(searchKeyword, ignoreCase = true) ||
                        it.homeContent.contains(searchKeyword, ignoreCase = true)
            })


            // 검색 결과에 맞는 RecyclerView의 어댑터를 갱신
            fragmentSearchBinding.recyclerViewSearch.adapter?.notifyDataSetChanged()

            // 검색에 결과가 없으면
            if (recyclerViewSearchList.isEmpty()) {
                // 메시지를 표시
                fragmentSearchBinding.textViewSearchEmptyProduct.visibility = View.VISIBLE
                fragmentSearchBinding.recyclerViewSearch.visibility = View.GONE
                fragmentSearchBinding.textViewSearchResultProductCount.visibility = View.GONE


            } else {
                // 결과가 있으면 리사이클러뷰 표시
                fragmentSearchBinding.textViewSearchEmptyProduct.visibility = View.GONE
                fragmentSearchBinding.recyclerViewSearch.visibility = View.VISIBLE
                fragmentSearchBinding.textViewSearchResultProductCount.visibility = View.VISIBLE

            }

            // 모든 이미지 로드가 완료된 후 ProgressBar 숨김
            fragmentSearchBinding.progressSearchProduct.visibility = View.GONE
            fragmentSearchBinding.recyclerViewSearch.visibility = View.VISIBLE

            // 검색 결과 개수 업데이트
            fragmentSearchBinding.searchViewModel?.textViewSearchResultProductCountText?.value = "총 ${recyclerViewSearchList.size} 개"
        }

    }
}