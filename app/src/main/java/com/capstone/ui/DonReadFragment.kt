package com.capstone.ui

import android.content.DialogInterface
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentDonReadBinding
import com.capstone.databinding.FragmentTipReadBinding
import com.capstone.databinding.RowDonReadImgBinding
import com.capstone.databinding.RowDonReviewBinding
import com.capstone.databinding.RowSearchListBinding
import com.capstone.databinding.RowTipReadImgBinding
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.model.HomeModel
import com.capstone.firebase.model.ReviewModel
import com.capstone.firebase.service.BoardService
import com.capstone.firebase.service.HomeService
import com.capstone.firebase.service.ReviewService
import com.capstone.firebase.service.UserService
import com.capstone.viewmodel.DonReadViewModel
import com.capstone.viewmodel.RowDonReadImgViewModel
import com.capstone.viewmodel.RowDonReviewViewModel
import com.capstone.viewmodel.RowSearchListViewModel
import com.capstone.viewmodel.RowTipReadImgViewModel
import com.capstone.viewmodel.TipReadViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class DonReadFragment (val mainFragment: MainFragment) : Fragment() {

    lateinit var fragmentDonReadBinding: FragmentDonReadBinding
    lateinit var shopActivity: ShopActivity

    // 현재 글의 문서 id를 담을 변수
    lateinit var boardDocumentId:String

    // 글 데이터를 담을 변수
    lateinit var homeModel: HomeModel


    // 이미지 RecyclerView를 구성하기 위해 사용할 Uri 리스트
    var recyclerViewList = MutableLiveData<MutableList<Uri>>()

    // 리뷰 RecyclerView를 구성하기 위해 사용할 Uri 리스트
    var recyclerViewReview = mutableListOf<ReviewModel>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        fragmentDonReadBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_don_read, container, false)
        fragmentDonReadBinding.donReadViewModel = DonReadViewModel(this@DonReadFragment)
        fragmentDonReadBinding.lifecycleOwner = this@DonReadFragment

        shopActivity = activity as ShopActivity


        // arguments의 값을 변수에 담아주는 메서드를 호출한다
        gettingArguments()
        // 글 데이터를 가져와 보여주는 메서드를 호출한다
        settingBoardData()
        // 삭제, 수정 아이콘 클릭 메서드
        iconModDel()
        // 이미지 데이터를 가져와 RecyclerView를 갱신하는 메서드
        refreshRecyclerView()
        // 메인 RecyclerView 구성 메서드 호출
        settingCartRecyclerView()
        // 리뷰 RecyclerView 구성 메서드
        settingSearchRecyclerView()
        // 리뷰 RecyclerView를 갱신하는 메서드
        refreshMainRecyclerView()
        // 툴바를 구성하는 메서드
        // settingToolbar()

        return fragmentDonReadBinding.root
    }


    // 리뷰 RecyclerView 구성 메서드
    private fun settingSearchRecyclerView() {
        fragmentDonReadBinding.apply {
            recyclerViewReview.layoutManager =
                GridLayoutManager(requireContext(), 1, GridLayoutManager.HORIZONTAL, false)
            recyclerViewReview.adapter = HomeRecyclerViewAdapter()
        }
    }


    // 리뷰 RecyclerView를 갱신하는 메서드
    private fun refreshMainRecyclerView() {
        CoroutineScope(Dispatchers.Main).launch {

            // 리뷰 목록을 가져온다.
            val work1 = async(Dispatchers.IO) {
                ReviewService.gettingReviewList(boardDocumentId)
            }
            recyclerViewReview.clear()
            recyclerViewReview = work1.await()

            // 리뷰 수를 업데이트
            fragmentDonReadBinding.textViewAdditionalRight.text = "(${recyclerViewReview.size})"

            // 리뷰 평점
            // 평점 평균 계산
            val averageRating = if (recyclerViewReview.isNotEmpty()) {
                // 리뷰가 있을 경우 평점 평균 계산
                val totalRating = recyclerViewReview.sumOf { it.reviewValue }  // reviewValue가 평점이라고 가정
                totalRating.toFloat() / recyclerViewReview.size
            } else {
                0f // 리뷰가 없으면 0
            }

            // 평균 평점을 텍스트뷰에 설정
            fragmentDonReadBinding.textViewSearchProductReview.text = "%.1f".format(averageRating)

            fragmentDonReadBinding.recyclerViewReview.adapter?.notifyDataSetChanged()


        }
    }

    // 홈 RecyclerView 어뎁터
    inner class HomeRecyclerViewAdapter :
        RecyclerView.Adapter<HomeRecyclerViewAdapter.HomeViewHolder>() {
        inner class HomeViewHolder(val rowDonReviewBinding: RowDonReviewBinding) :
            RecyclerView.ViewHolder(rowDonReviewBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeViewHolder {
            val rowDonReviewBinding = DataBindingUtil.inflate<RowDonReviewBinding>(
                layoutInflater,
                R.layout.row_don_review,
                parent,
                false
            )
            rowDonReviewBinding.rowDonReviewViewModel =
                RowDonReviewViewModel(this@DonReadFragment)
            rowDonReviewBinding.lifecycleOwner = this@DonReadFragment

            val homeViewHolder = HomeViewHolder(rowDonReviewBinding)


            return homeViewHolder
        }

        override fun getItemCount(): Int {
            return recyclerViewReview.size
        }


        override fun onBindViewHolder(holder: HomeViewHolder, position: Int) {

            // 닉네임
            holder.rowDonReviewBinding.rowDonReviewViewModel?.textViewSearchProductNameText?.value =
                recyclerViewReview[position].reviewNickName


            // 리뷰 내용
            holder.rowDonReviewBinding.rowDonReviewViewModel?.textViewSearchProductPriceText?.value =
                recyclerViewReview[position].reviewText

            // 별점
            holder.rowDonReviewBinding.rowDonReviewViewModel?.textViewSearchProductReviewText?.value =
                recyclerViewReview[position].reviewValue.toString()



        }
    }

    // 툴바를 구성하는 메서드
    fun settingToolbar() {

        // homeModel 초기화 여부 체크
        if (!::homeModel.isInitialized) {
            // homeModel이 아직 초기화 안됐으면 메뉴 안만듦
            return
        }

        // 본인 글이면 메뉴 안만듦
        if (homeModel.homeSeller == shopActivity.userDocumentID) {
            return
        }

        fragmentDonReadBinding.materialToolbarBoardContents.inflateMenu(R.menu.menu_don_read)
        fragmentDonReadBinding.materialToolbarBoardContents.setOnMenuItemClickListener {
            when(it.itemId){
                R.id.menu_item_chat ->{

                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()

                    // 기존 채팅방 확인
                    db.collection("UserData")
                        .document(homeModel.homeSeller)  // homeModel.homeSeller는 문서 ID
                        .get()
                        .addOnSuccessListener { userDocument ->
                            val targetUserId = userDocument.getString("userId") // 문서에서 userId 필드값 가져오기

                            if (targetUserId == null) {
                                shopActivity.showToast("사용자 정보에 userId가 없습니다.")
                            } else {
                                // 채팅방 확인
                                db.collection("chattingRooms")
                                    .whereEqualTo("chattingRoomUserId", shopActivity.userId)
                                    .whereEqualTo("chattingRoomUserIdCounterpart", targetUserId)  // 이제 userId 필드 값으로 비교
                                    .get()
                                    .addOnSuccessListener { documents ->
                                        if (documents.size() > 0) {

                                            // 채팅방 이동
                                            val bundle = Bundle()
                                            bundle.putString("chattingRoomUserIdCounterpart", targetUserId)

                                            mainFragment.replaceFragment(
                                                ShopSubFragmentName.CHATTING_FRAGMENT,
                                                true,
                                                true,
                                                bundle
                                            )

                                        } else {
                                            // 기존 채팅방이 없으면 새로운 채팅방 생성
                                            val chatRoomId = generateRandomChatRoomId()

                                            // 채팅방 문서 생성
                                            val chatRoomData = hashMapOf(
                                                "chattingRoomBlock" to false,
                                                "chattingRoomUserId" to shopActivity.userId,
                                                "chattingRoomUserIdCounterpart" to targetUserId,  // userId 필드를 사용
                                            )

                                            db.collection("chattingRooms")
                                                .document(chatRoomId)
                                                .set(chatRoomData)
                                                .addOnSuccessListener {
                                                    Toast.makeText(
                                                        shopActivity,
                                                        "채팅방이 생성되었습니다.",
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                    // 채팅방 이동
                                                    val bundle = Bundle()
                                                    bundle.putString("chattingRoomUserIdCounterpart", targetUserId)

                                                    mainFragment.replaceFragment(
                                                        ShopSubFragmentName.CHATTING_FRAGMENT,
                                                        true,
                                                        true,
                                                        bundle
                                                    )
                                                }
                                        }
                                    }
                            }
                        }



                }
                R.id.menu_item_point -> {

                    val builder = MaterialAlertDialogBuilder(shopActivity)
                    builder.setTitle("포인트 전달")
                    builder.setMessage("포인트를 전달하시겠습니까?")
                    builder.setNegativeButton("취소", null)
                    builder.setPositiveButton("확인") { _, _ ->

                        val db = FirebaseFirestore.getInstance()
                        val priceToTransfer = homeModel.homePrice

                        val myDocRef = db.collection("UserData").document(shopActivity.userDocumentID)
                        val sellerDocRef = db.collection("UserData").document(homeModel.homeSeller)

                        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val currentDate = dateFormat.format(Date())

                        db.runTransaction { transaction ->

                            // 내 포인트 확인
                            val mySnapshot = transaction.get(myDocRef)
                            val sellerSnapshot = transaction.get(sellerDocRef)

                            val myPoint = mySnapshot.getLong("userPoint") ?: 0L
                            val sellerPoint = sellerSnapshot.getLong("userPoint") ?: 0L

                            // 기존 리스트 가져오기
                            val myPointList = mySnapshot.get("userPointList") as? ArrayList<String> ?: arrayListOf()
                            val sellerPointList = sellerSnapshot.get("userPointList") as? ArrayList<String> ?: arrayListOf()

                            // 포인트 기록 메시지
                            val myLog = "$currentDate : '${homeModel.homeTitle}' 글에 대해 ${homeModel.homePrice}P를 사용했습니다."
                            val sellerLog = "$currentDate : '${homeModel.homeTitle}' 글에 대해 ${homeModel.homePrice}P를 ${shopActivity.userName}님으로부터 받았습니다."

                            if (myPoint < priceToTransfer) {
                                throw FirebaseFirestoreException("포인트 부족", FirebaseFirestoreException.Code.ABORTED)
                            }

                            myPointList.add(0, myLog)
                            sellerPointList.add(0, sellerLog)

                            // 포인트 내역 리스트 업데이트
                            transaction.update(myDocRef, "userPointList", myPointList)
                            transaction.update(sellerDocRef, "userPointList", sellerPointList)

                            // 리뷰 작성 가능 문서 리스트 업데이트
                            transaction.update(myDocRef, "userPossibleReviewList" , FieldValue.arrayUnion(homeModel.homeDocumentId))


                            // 포인트 계산 및 업데이트
                            transaction.update(myDocRef, "userPoint", myPoint - priceToTransfer)
                            transaction.update(sellerDocRef, "userPoint", sellerPoint + priceToTransfer)

                        }.addOnSuccessListener {
                            Toast.makeText(shopActivity, "포인트를 성공적으로 전달했습니다.", Toast.LENGTH_SHORT).show()
                        }.addOnFailureListener { e ->
                            if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.ABORTED) {
                                // 포인트 부족 경고 다이얼로그
                                MaterialAlertDialogBuilder(shopActivity)
                                    .setTitle("경고")
                                    .setMessage("보유 포인트가 부족합니다.")
                                    .setPositiveButton("확인", null)
                                    .show()
                            } else {
                                Toast.makeText(shopActivity, "오류 발생: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    builder.show()
                }

            }
            true
        }
    }

    // 이미지 데이터를 가져와 RecyclerView를 갱신하는 메서드
    fun refreshRecyclerView() {
        CoroutineScope(Dispatchers.Main).launch {
            val work1 = async(Dispatchers.IO) {
                // productDocumentId와 일치하는 데이터 상세 사진 가져오기
                HomeService.gettingImageList(boardDocumentId)
            }
            recyclerViewList.postValue(work1.await().toMutableList())

            fragmentDonReadBinding.recyclerViewBoardContentsImages.adapter?.notifyDataSetChanged()
        }
    }

    // 이미지 RecyclerView 구성 메서드
    fun settingCartRecyclerView() {
        fragmentDonReadBinding.apply {
            recyclerViewBoardContentsImages.adapter = ProductImgRecyclerViewAdapter()
            recyclerViewBoardContentsImages.layoutManager = LinearLayoutManager(shopActivity)
        }
    }

    // 이미지 RecyclerView 어답터
    inner class ProductImgRecyclerViewAdapter :
        RecyclerView.Adapter<ProductImgRecyclerViewAdapter.ProductImgViewHolder>() {
        inner class ProductImgViewHolder(val rowDonReadImgBinding: RowDonReadImgBinding) :
            RecyclerView.ViewHolder(rowDonReadImgBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductImgViewHolder {
            val rowDonReadImgBinding =
                DataBindingUtil.inflate<RowDonReadImgBinding>(
                    layoutInflater,
                    R.layout.row_don_read_img,
                    parent,
                    false
                )
            rowDonReadImgBinding.rowDonReadImgViewModel =
                RowDonReadImgViewModel(this@DonReadFragment)
            rowDonReadImgBinding.lifecycleOwner = this@DonReadFragment

            val productImgViewHolder = ProductImgViewHolder(rowDonReadImgBinding)

            return productImgViewHolder
        }

        override fun getItemCount(): Int {
            return recyclerViewList.value?.size ?: 0
        }

        override fun onBindViewHolder(holder: ProductImgViewHolder, position: Int) {
            val imageUri = recyclerViewList.value?.get(position)
            if (imageUri != null) {
                // URI를 ImageView에 설정
                shopActivity.showServiceImage(
                    imageUri,
                    holder.rowDonReadImgBinding.rowImageViewProductInfoImg
                )
            }
        }
    }

    // 이전 화면으로 돌아가는 메서드
    fun movePrevFragment(){
        mainFragment.removeFragment(ShopSubFragmentName.DON_WRITE_FRAGMENT)
        mainFragment.removeFragment(ShopSubFragmentName.DON_READ_FRAGMENT)
    }

    // arguments의 값을 변수에 담아준다.
    fun gettingArguments(){
        boardDocumentId = arguments?.getString("homeDocumentId")!!
    }

    // 글 데이터를 가져와 보여주는 메서드
    fun settingBoardData(){
        // 서버에서 데이터를 가져온다.
        CoroutineScope(Dispatchers.Main).launch {
            val work1 = async(Dispatchers.IO){
                HomeService.selectBoardDataOneById(boardDocumentId)
            }
            homeModel = work1.await()
            // 데이터 초기화 완료되었으니 툴바 세팅 다시 호출
            settingToolbar()

            fragmentDonReadBinding.apply {

                val formattedDate = formatTimestampToDate(homeModel.homeTimeStamp)
                donReadViewModel?.textFieldTipReadTime?.value = formattedDate
                donReadViewModel?.textFieldTipReadName?.value = homeModel.homeName
                donReadViewModel?.textFieldTipReadTitle?.value = homeModel.homeTitle
                donReadViewModel?.textFieldTipReadContent?.value = homeModel.homeContent
                donReadViewModel?.textFieldTipReadPoint?.value = "${homeModel.homePrice}P"

                // 작성자와 로그인한 사람이 같으면 수정, 삭제 아이콘을 보기에 한다.
                if(homeModel.homeSeller == shopActivity.userDocumentID){
                    imageViewBoardContentsEdit.isVisible = true
                    imageViewBoardContentsDelete.isVisible = true
                }else{
                    // 아니면 숨김
                    imageViewBoardContentsEdit.isVisible = false
                    imageViewBoardContentsDelete.isVisible = false
                }
            }
        }
    }


    // 타임스탬프 형식 yyyy-mm-dd로 변환
    fun formatTimestampToDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    // 삭제, 수정 아이콘 누르면
    fun iconModDel(){
        fragmentDonReadBinding.apply {
            // 수정 아이콘 클릭 시
            imageViewBoardContentsEdit.setOnClickListener{
                // 글의 문서 번호를 전달한다.
                val dataBundle = Bundle()
                dataBundle.putString("boardDocumentId", boardDocumentId)
                mainFragment.replaceFragment(ShopSubFragmentName.DON_MODIFY_FRAGMENT, true, true, dataBundle)
            }

            // 삭제 아이콘 클릭 시
            imageViewBoardContentsDelete.setOnClickListener{
                val builder = MaterialAlertDialogBuilder(shopActivity)
                builder.setTitle("글 삭제")
                builder.setMessage("삭제시 복구할 수 없습니다")
                builder.setNegativeButton("취소", null)
                builder.setPositiveButton("삭제"){ dialogInterface: DialogInterface, i: Int ->
                    proBoardDelete()
                }
                builder.show()
            }
        }
    }

    // 글 삭제 처리 메서드
    fun proBoardDelete(){
        CoroutineScope(Dispatchers.Main).launch {

            // 글 정보를 삭제한다.
            val work2 = async(Dispatchers.IO){
                HomeService.deleteBoardData(boardDocumentId)
            }
            work2.join()

            // 리뷰도 삭제
            val work3 = async(Dispatchers.IO){
                ReviewService.deleteBoardReview(boardDocumentId)
            }
            work3.join()

            // 위시도 삭제
            val work4 = async(Dispatchers.IO){
                UserService.deleteBoardWish(boardDocumentId)
            }
            work4.join()


            // 글 목록 화면으로 이동한다.
            mainFragment.removeFragment(ShopSubFragmentName.DON_READ_FRAGMENT)
        }
    }

    // 임의의 길이 (예: 16글자)
    fun generateRandomChatRoomId(length: Int = 16): String {
        val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..length)
            .map { chars.random() }
            .joinToString("")
    }

}