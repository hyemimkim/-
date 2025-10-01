package com.capstone.ui

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentReviewWriteBinding
import com.capstone.firebase.model.ReplyModel
import com.capstone.firebase.model.ReviewModel
import com.capstone.firebase.service.BoardService
import com.capstone.firebase.service.CommentService
import com.capstone.firebase.service.ReviewService
import com.capstone.util.ReplyState
import com.capstone.util.ReviewState
import com.capstone.viewmodel.ReviewWriteViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReviewWriteFragment(val mainFragment: MainFragment) : Fragment() {

    private lateinit var fragmentReviewWriteBinding: FragmentReviewWriteBinding
    private lateinit var shopActivity: ShopActivity

    // 리뷰 작성 글의 문서 id를 담을 변수
    lateinit var boardDocumentId:String
    // 작성 글 작성자 닉네임을 담을 변수
    lateinit var boardNickname:String

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        fragmentReviewWriteBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_review_write, container, false)
        fragmentReviewWriteBinding.reviewWriteViewModel = ReviewWriteViewModel(this@ReviewWriteFragment)
        fragmentReviewWriteBinding.lifecycleOwner = viewLifecycleOwner

        shopActivity = activity as ShopActivity

        // arguments의 값을 변수에 담아주는 메서드를 호출한다
        gettingArguments()

        return fragmentReviewWriteBinding.root
    }



    // arguments의 값을 변수에 담아준다.
    fun gettingArguments(){
        boardDocumentId = arguments?.getString("homeDocumentId")!!
        boardNickname = arguments?.getString("boardNickname")!!
    }

    fun movePrevFragment() {
        mainFragment.removeFragment(ShopSubFragmentName.REVIEW_WRITE_FRAGMENT)
    }

    fun saveReview() {
        fragmentReviewWriteBinding.apply {
            // 별점
            val reviewValue2 = reviewWriteViewModel?.ratingBarWriteProductReviewRate?.value
            // 리뷰 내용
            val reviewText2 =
                reviewWriteViewModel?.textInputLayoutWriteProductReviewContentText?.value
            // 리뷰 작성자 닉네임
            val reviewNickName2 = shopActivity.userName
            // 날짜
            val replyTimeStamp2 = getCurrentDate()

            if (reviewText2.isNullOrEmpty() || reviewText2.length < 10) {
                shopActivity.showToast("리뷰를 최소 10자 이상 작성해주세요")
                return
            } else {

                CoroutineScope(Dispatchers.IO).launch {
                    val reviewModel = ReviewModel().apply {
                        if (reviewValue2 != null) {
                            reviewValue = reviewValue2.toDouble()
                        }
                        reviewText = reviewText2
                        reviewNickName = reviewNickName2
                        reviewBoardId = boardDocumentId
                        reviewBoardName = boardNickname
                        replyTimeStamp = replyTimeStamp2
                        reviewState = ReviewState.REVIEW_STATE_NORMAL
                    }


                    // 저장한다.
                    val work2 = async(Dispatchers.IO){
                        ReviewService.addReviewData(reviewModel)
                    }

                    // UserData에서 리뷰를 작성한 boardDocumentId 값을 삭제한다.
                    val userDocumentRef = FirebaseFirestore.getInstance()
                        .collection("UserData")
                        .document(shopActivity.userDocumentID)

                    userDocumentRef.get().addOnSuccessListener { document ->
                        if (document.exists()) {
                            // userPossibleReviewList 배열을 가져온다
                            val userPossibleReviewList = document.get("userPossibleReviewList") as? List<String> ?: return@addOnSuccessListener

                            // boardDocumentId 값이 배열에 있는지 확인하고 제거한다.
                            val updatedList = userPossibleReviewList.filterNot { it == boardDocumentId }

                            // 배열에서 값을 제거한 후, 다시 저장한다.
                            userDocumentRef.update("userPossibleReviewList", updatedList)
                                .addOnSuccessListener {
                                    // 삭제 성공 후의 처리
                                    Log.d("SaveReview", "boardDocumentId가 userPossibleReviewList에서 삭제되었습니다.")
                                }
                                .addOnFailureListener { e ->
                                    Log.e("SaveReview", "배열 업데이트 실패: ${e.message}")
                                }
                        } else {
                            Log.e("SaveReview", "문서가 존재하지 않습니다.")
                        }
                    }.addOnFailureListener { e ->
                        Log.e("SaveReview", "UserData 문서 가져오기 실패: ${e.message}")
                    }


                    mainFragment.removeFragment(ShopSubFragmentName.REVIEW_WRITE_FRAGMENT)


                }

            }

        }
    }

    // 현재 날짜를 반환하는 함수
    private fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = Date()
        return dateFormat.format(date)
    }

}