package com.capstone.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentViewPagerBinding
import com.capstone.databinding.RowSearchListBinding
import com.capstone.firebase.model.HomeModel
import com.capstone.firebase.service.HomeService
import com.capstone.firebase.service.UserService
import com.capstone.util.HomeCategory
import com.capstone.viewmodel.RowSearchListViewModel
import com.capstone.viewmodel.ViewPagerViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ViewPagerFragment (val mainFragment: MainFragment) : Fragment() {

    private lateinit var fragmentViewPagerBinding: FragmentViewPagerBinding
    private lateinit var shopActivity: ShopActivity

    // 기부 카테고리 값을 담을 변수
    private var categoryName: String? = null
    private lateinit var homeCategory: HomeCategory

    // 메인 RecyclerView를 구성하기 위해 사용할 리스트
    private var recyclerViewCategoryList = mutableListOf<HomeModel>()

    // 유저의 위시리스트에담겨있는 상품ID를 담을 리스트
    private var userWishProductIDList = mutableListOf<String>()

    companion object {
        private const val ARG_CATEGORY_NAME = "categoryName"

        fun newInstance(categoryName: String, mainFragment: MainFragment): ViewPagerFragment {
            val fragment = ViewPagerFragment(mainFragment)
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


        fragmentViewPagerBinding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_view_pager, container, false)
        fragmentViewPagerBinding.viewPagerViewModel =
            ViewPagerViewModel(this@ViewPagerFragment)
        fragmentViewPagerBinding.lifecycleOwner = this@ViewPagerFragment

        shopActivity = activity as ShopActivity

        // 전달받은 categoryName 처리
        categoryName = arguments?.getString(ARG_CATEGORY_NAME)
        // Log.d("test100", "Selected categoryName: $categoryName")

        // categoryName으로 ProductCategory 설정
        homeCategory = HomeCategory.values().find { it.str == categoryName }
            ?: HomeCategory.HOME_CATEGORY_DEFAULT
        // Log.d("test100", "HomeCategory: ${homeCategory.str}")

        // RecyclerView 구성을 위한 리스트를 초기화
        recyclerViewCategoryList.clear()

        // RecyclerView 초기 visibility 설정
        fragmentViewPagerBinding.textViewHomeEmptyProduct.visibility = View.GONE

        categoryName = arguments?.getString(ARG_CATEGORY_NAME)

        // recyclerView 구성 메서드 호출
        settingSearchRecyclerView()
        // 데이터를 가져와 RecyclerView 갱신 메서드 호출
        refreshMainRecyclerView()
        // 찜 목록을 가져오는 메서드 호출
        settingSearchUserWishList()

        // 이미 리사이클러뷰 목록을 가져온 경우 프로그래스바가 표시되지 않도록 한다.
        if (recyclerViewCategoryList.isEmpty()) {
            CoroutineScope(Dispatchers.Main).launch {
                HomeService.gettingProductList(homeCategory, shopActivity.userDocumentID)
            }
        }else{
            fragmentViewPagerBinding.progressViewPagerProduct.visibility = View.GONE
        }

        return fragmentViewPagerBinding.root
    }

    // 유저의 위시리스트를 가져온다
    private fun settingSearchUserWishList() {
        // 유저 컬렉션에서 유저의 제품 ID가 담긴 리스트를 가져온다
        CoroutineScope(Dispatchers.Main).launch {
            var work = async(Dispatchers.IO) {
                UserService.gettingWishListByUserID(shopActivity.userDocumentID)
            }
            userWishProductIDList = work.await()
        }
        fragmentViewPagerBinding.recyclerViewHome.adapter?.notifyDataSetChanged()
    }

    // RecyclerView를 갱신하는 메서드
    private fun refreshMainRecyclerView() {
        CoroutineScope(Dispatchers.Main).launch {

            // 프로그레스바 표시
            fragmentViewPagerBinding.progressViewPagerProduct.visibility = View.VISIBLE
            fragmentViewPagerBinding.recyclerViewHome.visibility = View.GONE

            // 상품 목록을 가져온다.
            val work1 = async(Dispatchers.IO) {
                HomeService.gettingProductList(homeCategory, shopActivity.userDocumentID)
            }
            recyclerViewCategoryList.clear()
            recyclerViewCategoryList.addAll(work1.await())

            fragmentViewPagerBinding.recyclerViewHome.adapter?.notifyDataSetChanged()

            // 검색에 결과가 없으면
            if (recyclerViewCategoryList.isEmpty()) {
                // 메시지를 표시
                fragmentViewPagerBinding.textViewHomeEmptyProduct.visibility = View.VISIBLE
            } else {
                // 결과가 있으면 리사이클러뷰 표시
                fragmentViewPagerBinding.textViewHomeEmptyProduct.visibility = View.GONE
            }

            // 모든 이미지 로드가 완료된 후 ProgressBar 숨김
            fragmentViewPagerBinding.progressViewPagerProduct.visibility = View.GONE
            fragmentViewPagerBinding.recyclerViewHome.visibility = View.VISIBLE

        }
    }

    // 홈 RecyclerView 구성 메서드
    private fun settingSearchRecyclerView() {
        fragmentViewPagerBinding.apply {
            recyclerViewHome.layoutManager = GridLayoutManager(requireContext(), 1)
            recyclerViewHome.adapter = HomeRecyclerViewAdapter()
        }
    }

    // 홈 RecyclerView 어뎁터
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
                RowSearchListViewModel(this@ViewPagerFragment)
            rowSearchListBinding.lifecycleOwner = this@ViewPagerFragment

            val homeViewHolder = HomeViewHolder(rowSearchListBinding)

            // 리사이클러뷰 항목 클릭시 상세 거래 완료 내역 보기 화면으로 이동
            rowSearchListBinding.root.setOnClickListener {
                // 사용자가 누른 항목의 게시글 문서 번호를 담아서 전달
                val dataBundle = Bundle()
                dataBundle.putString(
                    "homeDocumentId",
                    recyclerViewCategoryList[homeViewHolder.adapterPosition].homeDocumentId
                )


                mainFragment.replaceFragment(ShopSubFragmentName.DON_READ_FRAGMENT, true, true, dataBundle)
            }

            // 유저 찜목록으로 추가할 클릭리스너
            rowSearchListBinding.imageButtonSearchSetWishList.setOnClickListener {
                rowSearchListBinding.apply {
                    val isFilled = imageButtonSearchSetWishList.tag == "filled"
                    if (isFilled) {
                        // Outline으로 변경
                        imageButtonSearchSetWishList.setImageResource(R.drawable.bookmark_outline_24px)
                        imageButtonSearchSetWishList.imageTintList = ColorStateList.valueOf(
                            ContextCompat.getColor(
                                homeViewHolder.itemView.context,
                                R.color.mainColor
                            )
                        )
                        imageButtonSearchSetWishList.tag = "outline" // 태그 업데이트

                        CoroutineScope(Dispatchers.Main).launch {
                            val deleteWishList = async(Dispatchers.IO) {
                                UserService.deleteUserWishList(
                                    shopActivity.userDocumentID,
                                    recyclerViewCategoryList[homeViewHolder.adapterPosition].homeDocumentId
                                )
                            }
                            deleteWishList.await()
                        }

                    } else {
                        // Filled로 변경
                        imageButtonSearchSetWishList.setImageResource(R.drawable.bookmark_filled_24px)
                        imageButtonSearchSetWishList.imageTintList = ColorStateList.valueOf(
                            ContextCompat.getColor(
                                homeViewHolder.itemView.context,
                                R.color.mainColor
                            )
                        )
                        imageButtonSearchSetWishList.tag = "filled" // 태그 업데이트

                        CoroutineScope(Dispatchers.Main).launch {
                            val addWishList = async(Dispatchers.IO) {
                                UserService.addUserWishList(
                                    shopActivity.userDocumentID,
                                    recyclerViewCategoryList[homeViewHolder.adapterPosition].homeDocumentId
                                )
                            }
                            addWishList.await()
                        }
                    }
                }
            }



            return homeViewHolder
        }

        override fun getItemCount(): Int {
            if (recyclerViewCategoryList.isEmpty()) {
                fragmentViewPagerBinding.apply {
                    textViewHomeEmptyProduct?.text = "작성글이 없습니다.\uD83D\uDE22"
                }
            }
            return recyclerViewCategoryList.size
        }

        override fun onBindViewHolder(holder: HomeViewHolder, position: Int) {

            // 제목
            holder.rowSearchListBinding.rowSearchListViewModel?.textViewSearchProductNameText?.value =
                recyclerViewCategoryList[position].homeTitle

//            // 리뷰 평점
//            holder.rowSearchListBinding.rowSearchListViewModel?.textViewSearchProductReviewText?.value =
//                recyclerViewCategoryList[position].homeRating.toString()




            val homeDocumentId = recyclerViewCategoryList[position].homeDocumentId

            CoroutineScope(Dispatchers.Main).launch {
                val averageRating = withContext(Dispatchers.IO) {
                    // ReviewData 컬렉션에서 reviewDocumentId == homeDocumentId 인 문서들 가져오기
                    val snapshot = Firebase.firestore.collection("ReviewData")
                        .whereEqualTo("reviewBoardId", homeDocumentId)
                        .get()
                        .await()

                    val ratings = snapshot.documents.mapNotNull {
                        it.getDouble("reviewValue")
                    }

                    // 평균 계산
                    if (ratings.isNotEmpty()) {
                        String.format("%.1f", ratings.average()) // 소수점 1자리까지 포맷
                    } else {
                        "0.0" // 리뷰 없을 때 기본값
                    }
                }

                holder.rowSearchListBinding.rowSearchListViewModel?.textViewSearchProductReviewText?.value =
                    averageRating
            }






            // 위시
            holder.rowSearchListBinding.imageButtonSearchSetWishList.apply {
                if (userWishProductIDList.isNotEmpty()) {
                    if (userWishProductIDList.contains(recyclerViewCategoryList[position].homeDocumentId)) {
                        setImageResource(R.drawable.bookmark_filled_24px) // 초기 아이콘
                        imageTintList = ColorStateList.valueOf(
                            ContextCompat.getColor(holder.itemView.context, R.color.mainColor)
                        )
                        tag = "filled" // 초기 태그
                    } else {
                        setImageResource(R.drawable.bookmark_outline_24px) // 초기 아이콘
                        imageTintList = ColorStateList.valueOf(
                            ContextCompat.getColor(holder.itemView.context, R.color.mainColor)
                        )
                        tag = "outline" // 초기 태그
                    }
                }else{
                    setImageResource(R.drawable.bookmark_outline_24px) // 초기 아이콘
                    imageTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(holder.itemView.context, R.color.mainColor)
                    )
                    tag = "outline" // 초기 태그
                }
            }


            // 썸네일 이미지
            val imageUrl = recyclerViewCategoryList[position].homeMainImage // 현재 항목의 이미지 URL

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
                "${recyclerViewCategoryList[position].homePrice}P"


        }
    }
}