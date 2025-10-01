package com.capstone.ui

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentMyReViewPagerBinding
import com.capstone.databinding.FragmentMyViewPagerBinding
import com.capstone.databinding.RowBoardListBinding
import com.capstone.databinding.RowMyReviewBinding
import com.capstone.databinding.RowReviewPossibleBinding
import com.capstone.databinding.RowSearchListBinding
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.model.HomeModel
import com.capstone.firebase.model.ReviewModel
import com.capstone.firebase.service.BoardService
import com.capstone.firebase.service.HomeService
import com.capstone.firebase.service.ReviewService
import com.capstone.ui.MyViewPagerFragment.Companion
import com.capstone.util.MyReWriting
import com.capstone.util.MyWriting
import com.capstone.viewmodel.MyReViewPagerViewModel
import com.capstone.viewmodel.MyViewPagerViewModel
import com.capstone.viewmodel.RowMyReviewViewModel
import com.capstone.viewmodel.RowReviewPossibleViewModel
import com.capstone.viewmodel.RowSearchListViewModel
import com.capstone.viewmodel.RowTipViewModel
import com.google.android.material.divider.MaterialDividerItemDecoration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MyReViewPagerFragment(val mainFragment: MainFragment) : Fragment() {

    private lateinit var fragmentMyReViewPagerBinding: FragmentMyReViewPagerBinding
    private lateinit var shopActivity: ShopActivity



    // 기부 카테고리 값을 담을 변수
    private var categoryName: String? = null
    private lateinit var homeCategory: MyReWriting

    // 작성 가능 글 RecyclerView를 구성하기 위해 사용할 리스트
    private var homeModelList  = mutableListOf<HomeModel>()

    // 작성 리뷰 RecyclerView를 구성하기 위해 사용할 리스트
    private var boardModelList  = mutableListOf<CombinedModel>()

    companion object {
        private const val ARG_CATEGORY_NAME = "categoryName3"

        fun newInstance(categoryName: String, mainFragment: MainFragment): MyReViewPagerFragment {
            val fragment = MyReViewPagerFragment(mainFragment)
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

        fragmentMyReViewPagerBinding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_my_re_view_pager, container, false)
        fragmentMyReViewPagerBinding.myReViewPagerViewModel =
            MyReViewPagerViewModel(this@MyReViewPagerFragment)
        fragmentMyReViewPagerBinding.lifecycleOwner = this@MyReViewPagerFragment

        shopActivity = activity as ShopActivity



        // 전달받은 categoryName 처리
        categoryName = arguments?.getString(ARG_CATEGORY_NAME)
        Log.d("test100", "Selected categoryName: $categoryName")

        // categoryName으로 ProductCategory 설정
        homeCategory = MyReWriting.values().find { it.str == categoryName }
            ?: MyReWriting.MY_RE_WRITING_HOME
        Log.d("test100", "HomeCategory: ${homeCategory.str}")

        // RecyclerView 구성을 위한 리스트를 초기화
        boardModelList .clear()
        homeModelList .clear()

        // RecyclerView 초기 visibility 설정
        fragmentMyReViewPagerBinding.textViewHomeEmptyProduct.visibility = View.GONE

        categoryName = arguments?.getString(ARG_CATEGORY_NAME)


        // 각 탭에 맞는 데이터 설정
        setRecyclerViewForCategory()

        // 이미 리사이클러뷰 목록을 가져온 경우 프로그래스바가 표시되지 않도록 한다.
        if (boardModelList.isEmpty()) {
            CoroutineScope(Dispatchers.Main).launch {
                ReviewService.gettingAllList2(shopActivity.userName)
            }
            fragmentMyReViewPagerBinding.progressViewPagerProduct.visibility = View.VISIBLE

        }else if(homeModelList.isEmpty()){
            CoroutineScope(Dispatchers.Main).launch {
                ReviewService.gettingAllList(shopActivity.userDocumentID)
            }
            fragmentMyReViewPagerBinding.progressViewPagerProduct.visibility = View.VISIBLE

        }
        else{
            fragmentMyReViewPagerBinding.progressViewPagerProduct.visibility = View.GONE
        }


        return fragmentMyReViewPagerBinding.root
    }



    // 리뷰 쓰러 가기
    fun goToReview(position: Int){

        // 사용자가 누른 항목의 게시글 문서 번호를 담아서 전달
        val dataBundle = Bundle()

        dataBundle.putString(
            "homeDocumentId",
            homeModelList[position].homeDocumentId
        )

        dataBundle.putString(
            "boardNickname",
            homeModelList[position].homeName
        )

        mainFragment.replaceFragment(ShopSubFragmentName.REVIEW_WRITE_FRAGMENT, true, true, dataBundle)
    }

    // 카테고리에 맞는 RecyclerView 설정
    private fun setRecyclerViewForCategory() {
        if (homeCategory == MyReWriting.MY_RE_WRITING_HOME) {
            // 작성 가능 글
            settingSearchRecyclerView()
            refreshMainRecyclerView()
        } else {
            // 내 리뷰
            settingSearchRecyclerView2()
            refreshBoardRecyclerView()

        }
    }


    // 홈 RecyclerView 구성 메서드
    private fun settingSearchRecyclerView() {
        fragmentMyReViewPagerBinding.apply {
            recyclerViewHome.layoutManager = GridLayoutManager(requireContext(), 1)
            recyclerViewHome.adapter = HomeRecyclerViewAdapter()

            val deco = MaterialDividerItemDecoration(shopActivity, MaterialDividerItemDecoration.VERTICAL).apply {
                dividerColor = ContextCompat.getColor(shopActivity, R.color.gray100)
            }
            recyclerViewHome.addItemDecoration(deco)
        }
    }

    // 팁 RecyclerView 구성 메서드
    private fun settingSearchRecyclerView2() {
        fragmentMyReViewPagerBinding.apply {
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
            fragmentMyReViewPagerBinding.progressViewPagerProduct.visibility = View.VISIBLE
            fragmentMyReViewPagerBinding.recyclerViewHome.visibility = View.GONE


            val work1 = async(Dispatchers.IO) {
                ReviewService.gettingAllList(shopActivity.userDocumentID)
            }

            Log.d("test", "HomeModel data: ${work1.await()}")

            homeModelList.clear()
            homeModelList = work1.await()

            fragmentMyReViewPagerBinding.recyclerViewHome.adapter?.notifyDataSetChanged()

            // 검색에 결과가 없으면
            if (homeModelList.isEmpty()) {
                // 메시지를 표시
                fragmentMyReViewPagerBinding.textViewHomeEmptyProduct.visibility = View.VISIBLE
            } else {
                // 결과가 있으면 리사이클러뷰 표시
                fragmentMyReViewPagerBinding.textViewHomeEmptyProduct.visibility = View.GONE
            }

            // 모든 이미지 로드가 완료된 후 ProgressBar 숨김
            fragmentMyReViewPagerBinding.progressViewPagerProduct.visibility = View.GONE
            fragmentMyReViewPagerBinding.recyclerViewHome.visibility = View.VISIBLE
        }
    }

    // BoardModel에 대한 리사이클러뷰 갱신
    private fun refreshBoardRecyclerView() {


        CoroutineScope(Dispatchers.Main).launch {

            // 프로그레스바 표시
            fragmentMyReViewPagerBinding.progressViewPagerProduct.visibility = View.VISIBLE
            fragmentMyReViewPagerBinding.recyclerViewHome.visibility = View.GONE

            val work1 = async(Dispatchers.IO) {
                ReviewService.gettingAllList2(shopActivity.userName)
            }

            Log.d("test", "BoardModel data: ${work1.await()}")

            boardModelList.clear()
            boardModelList = work1.await()

            fragmentMyReViewPagerBinding.recyclerViewHome.adapter?.notifyDataSetChanged()

            // 검색에 결과가 없으면
            if (boardModelList.isEmpty()) {
                // 메시지를 표시
                fragmentMyReViewPagerBinding.textViewHomeEmptyProduct.visibility = View.VISIBLE
            } else {
                // 결과가 있으면 리사이클러뷰 표시
                fragmentMyReViewPagerBinding.textViewHomeEmptyProduct.visibility = View.GONE
            }

            // 모든 이미지 로드가 완료된 후 ProgressBar 숨김
            fragmentMyReViewPagerBinding.progressViewPagerProduct.visibility = View.GONE
            fragmentMyReViewPagerBinding.recyclerViewHome.visibility = View.VISIBLE
        }

    }

    // HomeModel RecyclerView 어댑터
    inner class HomeRecyclerViewAdapter :
        RecyclerView.Adapter<HomeRecyclerViewAdapter.HomeViewHolder>() {
        inner class HomeViewHolder(val rowReviewPossibleBinding: RowReviewPossibleBinding) :
            RecyclerView.ViewHolder(rowReviewPossibleBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeViewHolder {
            val rowReviewPossibleBinding = DataBindingUtil.inflate<RowReviewPossibleBinding>(
                layoutInflater,
                R.layout.row_review_possible,
                parent,
                false
            )
            rowReviewPossibleBinding.rowReviewPossibleViewModel =
                RowReviewPossibleViewModel(this@MyReViewPagerFragment)
            rowReviewPossibleBinding.lifecycleOwner = this@MyReViewPagerFragment

            val homeViewHolder = HomeViewHolder(rowReviewPossibleBinding)

            // 버튼 클릭 리스너 설정
            rowReviewPossibleBinding.reviewButton.setOnClickListener {
                val pos = homeViewHolder.adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    // 클릭된 위치의 pos를 goToReview에 전달
                    goToReview(pos)
                }
            }

            // 리사이클러뷰 항목 클릭시 상세 거래 완료 내역 보기 화면으로 이동
            rowReviewPossibleBinding.root.setOnClickListener {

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
                fragmentMyReViewPagerBinding.apply {
                    textViewHomeEmptyProduct?.text = "작성 가능한 리뷰가 없습니다.\uD83D\uDE22"
                }
            }
            return homeModelList.size
        }

        override fun onBindViewHolder(holder: HomeViewHolder, position: Int) {

            // 제목
            holder.rowReviewPossibleBinding.rowReviewPossibleViewModel?.textViewProductNameText?.value =
                homeModelList[position].homeTitle

            // 내용
            holder.rowReviewPossibleBinding.rowReviewPossibleViewModel?.textViewProductContentText?.value =
                "${homeModelList[position].homeContent}"


            // 썸네일 이미지
            val imageUrl = homeModelList[position].homeMainImage // 현재 항목의 이미지 URL

            CoroutineScope(Dispatchers.Main).launch {
                try {
                    val imageUrl = withContext(Dispatchers.IO) {
                        HomeService.gettingImage(imageUrl)
                    }

                    // Glide로 이미지 로드
                    Glide.with(holder.rowReviewPossibleBinding.root.context)
                        .load(imageUrl)
                        .placeholder(R.drawable.home_24px)
                        .error(R.drawable.home_24px)
                        .into(holder.rowReviewPossibleBinding.imageViewSearchProduct)


                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }


        }
    }

    // BoardModel RecyclerView 어댑터
    inner class BoardRecyclerViewAdapter() :
        RecyclerView.Adapter<BoardRecyclerViewAdapter.BoardViewHolder>() {
        inner class BoardViewHolder(val rowMyReviewBinding: RowMyReviewBinding) :
            RecyclerView.ViewHolder(rowMyReviewBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoardViewHolder {
            val rowMyReviewBinding = DataBindingUtil.inflate<RowMyReviewBinding>(layoutInflater, R.layout.row_my_review, parent, false)
            rowMyReviewBinding.rowMyReviewViewModel = RowMyReviewViewModel(this@MyReViewPagerFragment)
            rowMyReviewBinding.lifecycleOwner = this@MyReViewPagerFragment

            val boardViewHolder = BoardViewHolder(rowMyReviewBinding)

            rowMyReviewBinding.root.setOnClickListener {
                // 사용자가 누른 항목의 게시글 문서 번호를 담아서 전달
                val dataBundle = Bundle()

                dataBundle.putString(
                    "homeDocumentId",
                    boardModelList[boardViewHolder.adapterPosition].homeModel.homeDocumentId
                )


                mainFragment.replaceFragment(ShopSubFragmentName.DON_READ_FRAGMENT, true, true, dataBundle)
            }

            return boardViewHolder
        }

        override fun getItemCount(): Int {
            if (boardModelList.isEmpty()) {
                fragmentMyReViewPagerBinding.apply {
                    textViewHomeEmptyProduct?.text = "작성 리뷰가 없습니다.\uD83D\uDE22"
                }
            }
            return boardModelList.size
        }

        override fun onBindViewHolder(holder: BoardViewHolder, position: Int) {
            holder.rowMyReviewBinding.rowMyReviewViewModel?.textViewProductNameText?.value = boardModelList[position].homeModel.homeTitle
            holder.rowMyReviewBinding.rowMyReviewViewModel?.textViewProductContentText?.value = boardModelList[position].homeModel.homeContent

            holder.rowMyReviewBinding.rowMyReviewViewModel?.ratingText?.value = boardModelList[position].reviewModel.reviewText
            holder.rowMyReviewBinding.rowMyReviewViewModel?.ratingValue?.value = boardModelList[position].reviewModel.reviewValue.toFloat()




            // 썸네일 이미지
            val imageUrl = boardModelList[position].homeModel.homeMainImage // 현재 항목의 이미지 URL

            CoroutineScope(Dispatchers.Main).launch {
                try {
                    val imageUrl = withContext(Dispatchers.IO) {
                        BoardService.gettingImage(imageUrl)
                    }

                    // Glide로 이미지 로드
                    Glide.with(holder.rowMyReviewBinding.root.context)
                        .load(imageUrl)
                        .placeholder(R.drawable.home_24px)
                        .error(R.drawable.home_24px)
                        .into(holder.rowMyReviewBinding.imageViewSearchProduct)


                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

}

data class CombinedModel(
    val homeModel: HomeModel,
    val reviewModel: ReviewModel
)
