package com.capstone.ui

import android.os.Bundle
import android.util.Log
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
import com.capstone.databinding.FragmentMyViewPagerBinding
import com.capstone.databinding.FragmentViewPagerBinding
import com.capstone.databinding.RowBoardListBinding
import com.capstone.databinding.RowSearchListBinding
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.model.HomeModel
import com.capstone.firebase.service.BoardService
import com.capstone.firebase.service.HomeService
import com.capstone.ui.TipFragment.MainRecyclerViewAdapter.MainViewHolder
import com.capstone.ui.ViewPagerFragment.Companion
import com.capstone.ui.ViewPagerFragment.HomeRecyclerViewAdapter.HomeViewHolder
import com.capstone.util.HomeCategory
import com.capstone.util.MyWriting
import com.capstone.viewmodel.MyViewPagerViewModel
import com.capstone.viewmodel.RowSearchListViewModel
import com.capstone.viewmodel.RowTipViewModel
import com.capstone.viewmodel.ViewPagerViewModel
import com.google.android.material.divider.MaterialDividerItemDecoration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyViewPagerFragment(val mainFragment: MainFragment) : Fragment() {

    private lateinit var fragmentMyViewPagerBinding: FragmentMyViewPagerBinding
    private lateinit var shopActivity: ShopActivity


    // 기부 카테고리 값을 담을 변수
    private var categoryName: String? = null
    private lateinit var homeCategory: MyWriting

    // 기부 글 RecyclerView를 구성하기 위해 사용할 리스트
    private var homeModelList  = mutableListOf<HomeModel>()

    // 팁 글 RecyclerView를 구성하기 위해 사용할 리스트
    private var boardModelList  = mutableListOf<BoardModel>()

    companion object {
        private const val ARG_CATEGORY_NAME = "categoryName2"

        fun newInstance(categoryName: String, mainFragment: MainFragment): MyViewPagerFragment {
            val fragment = MyViewPagerFragment(mainFragment)
            val args = Bundle()
            args.putString(ARG_CATEGORY_NAME, categoryName)
            fragment.arguments = args
            return fragment
        }
    }



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {


        fragmentMyViewPagerBinding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_my_view_pager, container, false)
        fragmentMyViewPagerBinding.myViewPagerViewModel =
            MyViewPagerViewModel(this@MyViewPagerFragment)
        fragmentMyViewPagerBinding.lifecycleOwner = this@MyViewPagerFragment

        shopActivity = activity as ShopActivity


        // 전달받은 categoryName 처리
        categoryName = arguments?.getString(ARG_CATEGORY_NAME)
        Log.d("test100", "Selected categoryName: $categoryName")

        // categoryName으로 ProductCategory 설정
        homeCategory = MyWriting.values().find { it.str == categoryName }
            ?: MyWriting.MY_WRITING_HOME
        Log.d("test100", "HomeCategory: ${homeCategory.str}")

        // RecyclerView 구성을 위한 리스트를 초기화
        boardModelList .clear()
        homeModelList .clear()

        // RecyclerView 초기 visibility 설정
        fragmentMyViewPagerBinding.textViewHomeEmptyProduct.visibility = View.GONE

        categoryName = arguments?.getString(ARG_CATEGORY_NAME)


        // 각 탭에 맞는 데이터 설정
        setRecyclerViewForCategory()

        // 이미 리사이클러뷰 목록을 가져온 경우 프로그래스바가 표시되지 않도록 한다.
        if (boardModelList.isEmpty()) {
            CoroutineScope(Dispatchers.Main).launch {
                BoardService.gettingBoardList2(shopActivity.userDocumentID)
            }
            fragmentMyViewPagerBinding.progressViewPagerProduct.visibility = View.VISIBLE

        }else if(homeModelList.isEmpty()){
            CoroutineScope(Dispatchers.Main).launch {
                HomeService.gettingAllList(shopActivity.userDocumentID)
            }
            fragmentMyViewPagerBinding.progressViewPagerProduct.visibility = View.VISIBLE

        }
        else{
            fragmentMyViewPagerBinding.progressViewPagerProduct.visibility = View.GONE
        }


        return fragmentMyViewPagerBinding.root


    }

    // 카테고리에 맞는 RecyclerView 설정
    private fun setRecyclerViewForCategory() {
        if (homeCategory == MyWriting.MY_WRITING_HOME) {
            // 기부 글 (HomeModel) 데이터 설정
            settingSearchRecyclerView()
            refreshMainRecyclerView()
        } else {
            // 팁 글 (BoardModel) 데이터 설정
            settingSearchRecyclerView2()
            refreshBoardRecyclerView()

        }
    }

    // 홈 RecyclerView 구성 메서드
    private fun settingSearchRecyclerView() {
        fragmentMyViewPagerBinding.apply {
            recyclerViewHome.layoutManager = GridLayoutManager(requireContext(), 1)
            recyclerViewHome.adapter = HomeRecyclerViewAdapter()
        }
    }

    // 팁 RecyclerView 구성 메서드
    private fun settingSearchRecyclerView2() {
        fragmentMyViewPagerBinding.apply {
            recyclerViewHome.layoutManager = GridLayoutManager(requireContext(), 1)
            recyclerViewHome.adapter = BoardRecyclerViewAdapter()

            val deco = MaterialDividerItemDecoration(shopActivity, MaterialDividerItemDecoration.VERTICAL).apply {
                dividerColor = ContextCompat.getColor(shopActivity, R.color.gray100)
            }
            recyclerViewHome.addItemDecoration(deco)
        }
    }



    // HomeModel에 대한 리사이클러뷰 갱신
    private fun refreshMainRecyclerView() {

        CoroutineScope(Dispatchers.Main).launch {

            // 프로그레스바 표시
            fragmentMyViewPagerBinding.progressViewPagerProduct.visibility = View.VISIBLE
            fragmentMyViewPagerBinding.recyclerViewHome.visibility = View.GONE


            val work1 = async(Dispatchers.IO) {
                HomeService.gettingAllList(shopActivity.userDocumentID)
            }

            Log.d("test", "HomeModel data: ${work1.await()}")

            homeModelList.clear()
            homeModelList.addAll(work1.await())

            fragmentMyViewPagerBinding.recyclerViewHome.adapter?.notifyDataSetChanged()

            // 검색에 결과가 없으면
            if (homeModelList.isEmpty()) {
                // 메시지를 표시
                fragmentMyViewPagerBinding.textViewHomeEmptyProduct.visibility = View.VISIBLE
            } else {
                // 결과가 있으면 리사이클러뷰 표시
                fragmentMyViewPagerBinding.textViewHomeEmptyProduct.visibility = View.GONE
            }

            // 모든 이미지 로드가 완료된 후 ProgressBar 숨김
            fragmentMyViewPagerBinding.progressViewPagerProduct.visibility = View.GONE
            fragmentMyViewPagerBinding.recyclerViewHome.visibility = View.VISIBLE
        }
    }

    // BoardModel에 대한 리사이클러뷰 갱신
    private fun refreshBoardRecyclerView() {


        CoroutineScope(Dispatchers.Main).launch {

            // 프로그레스바 표시
            fragmentMyViewPagerBinding.progressViewPagerProduct.visibility = View.VISIBLE
            fragmentMyViewPagerBinding.recyclerViewHome.visibility = View.GONE

            val work1 = async(Dispatchers.IO) {
                BoardService.gettingBoardList2(shopActivity.userDocumentID)
            }

            Log.d("test", "BoardModel data: ${work1.await()}")

            boardModelList.clear()
            boardModelList = work1.await()

            fragmentMyViewPagerBinding.recyclerViewHome.adapter?.notifyDataSetChanged()

            // 검색에 결과가 없으면
            if (boardModelList.isEmpty()) {
                // 메시지를 표시
                fragmentMyViewPagerBinding.textViewHomeEmptyProduct.visibility = View.VISIBLE
            } else {
                // 결과가 있으면 리사이클러뷰 표시
                fragmentMyViewPagerBinding.textViewHomeEmptyProduct.visibility = View.GONE
            }

            // 모든 이미지 로드가 완료된 후 ProgressBar 숨김
            fragmentMyViewPagerBinding.progressViewPagerProduct.visibility = View.GONE
            fragmentMyViewPagerBinding.recyclerViewHome.visibility = View.VISIBLE
        }

    }

    // HomeModel RecyclerView 어댑터
    inner class HomeRecyclerViewAdapter :
        RecyclerView.Adapter<HomeRecyclerViewAdapter.HomeViewHolder>() {
        inner class HomeViewHolder(val rowSearchListBinding: RowSearchListBinding) :
            RecyclerView.ViewHolder(rowSearchListBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeViewHolder {
            val rowSearchListBinding = DataBindingUtil.inflate<RowSearchListBinding>(
                layoutInflater,
                R.layout.row_search_list,
                parent,
                false
            )
            rowSearchListBinding.rowSearchListViewModel =
                RowSearchListViewModel(this@MyViewPagerFragment)
            rowSearchListBinding.lifecycleOwner = this@MyViewPagerFragment

            val homeViewHolder = HomeViewHolder(rowSearchListBinding)

            // 리사이클러뷰 항목 클릭시 상세 거래 완료 내역 보기 화면으로 이동
            rowSearchListBinding.root.setOnClickListener {
                // 사용자가 누른 항목의 게시글 문서 번호를 담아서 전달
                val dataBundle = Bundle()
                dataBundle.putString(
                    "homeDocumentId",
                    homeModelList[homeViewHolder.adapterPosition].homeDocumentId
                )


                mainFragment.replaceFragment(ShopSubFragmentName.DON_READ_FRAGMENT, true, true, dataBundle)
            }


            return homeViewHolder
        }

        override fun getItemCount(): Int {
            if (homeModelList.isEmpty()) {
                fragmentMyViewPagerBinding.apply {
                    textViewHomeEmptyProduct?.text = "작성글이 없습니다.\uD83D\uDE22"
                }
            }
            return homeModelList.size
        }

        override fun onBindViewHolder(holder: HomeViewHolder, position: Int) {

            // 제목
            holder.rowSearchListBinding.rowSearchListViewModel?.textViewSearchProductNameText?.value =
                homeModelList[position].homeTitle

            // 포인트
            holder.rowSearchListBinding.rowSearchListViewModel?.textViewSearchProductPriceText?.value =
                "${homeModelList[position].homePrice}P"

            // 이미지 안보이게 설정
            holder.rowSearchListBinding.imageViewReviewIcon.visibility = View.GONE

//            holder.rowSearchListBinding.rowSearchListViewModel?.textViewSearchProductReviewText?.value =
//                homeModelList[position].homeRating.toString()




            // 썸네일 이미지
            val imageUrl = homeModelList[position].homeMainImage // 현재 항목의 이미지 URL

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


        }
    }

    // BoardModel RecyclerView 어댑터
    inner class BoardRecyclerViewAdapter() :
        RecyclerView.Adapter<BoardRecyclerViewAdapter.BoardViewHolder>() {
        inner class BoardViewHolder(val rowBoardListBinding: RowBoardListBinding) :
            RecyclerView.ViewHolder(rowBoardListBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoardViewHolder {
            val rowBoardListBinding = DataBindingUtil.inflate<RowBoardListBinding>(layoutInflater, R.layout.row_board_list, parent, false)
            rowBoardListBinding.rowTipViewModel = RowTipViewModel(this@MyViewPagerFragment)
            rowBoardListBinding.lifecycleOwner = this@MyViewPagerFragment

            val boardViewHolder = BoardViewHolder(rowBoardListBinding)

            rowBoardListBinding.root.setOnClickListener {
                // 사용자가 누른 항목의 게시글 문서 번호를 담아서 전달한다.
                val dataBundle = Bundle()
                dataBundle.putString("boardDocumentId", boardModelList[boardViewHolder.adapterPosition].boardDocumentId)
                mainFragment.replaceFragment(ShopSubFragmentName.TIP_READ_FRAGMENT, true, true, dataBundle)
            }

            return boardViewHolder
        }

        override fun getItemCount(): Int {
            if (boardModelList.isEmpty()) {
                fragmentMyViewPagerBinding.apply {
                    textViewHomeEmptyProduct?.text = "작성글이 없습니다.\uD83D\uDE22"
                }
            }
            return boardModelList.size
        }

        override fun onBindViewHolder(holder: BoardViewHolder, position: Int) {
            holder.rowBoardListBinding.rowTipViewModel?.textViewRowTipTitleText?.value = boardModelList[position].boardTitle
            holder.rowBoardListBinding.rowTipViewModel?.textViewRowTipNameText?.value = boardModelList[position].boardWriterNickName


            // 썸네일 이미지
            val imageUrl = boardModelList[position].boardMainImage // 현재 항목의 이미지 URL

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


