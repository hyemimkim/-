package com.capstone.firebase.service

import android.util.Log
import com.capstone.firebase.model.HomeModel
import com.capstone.firebase.model.ReplyModel
import com.capstone.firebase.model.ReviewModel
import com.capstone.firebase.vo.HomeVO
import com.capstone.firebase.vo.ReviewVO
import com.capstone.ui.CombinedModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ReviewService {

    companion object{

        // 상세글 리뷰 불러오기
        suspend fun gettingReviewList(boardDocumentId: String): MutableList<ReviewModel> {
            val firestore = FirebaseFirestore.getInstance()
            val resultList = mutableListOf<ReviewModel>()

            val reviewSnapshot = firestore.collection("ReviewData")
                .whereEqualTo("reviewBoardId", boardDocumentId)
                .get()
                .await()

            for (document in reviewSnapshot.documents) {
                val reviewNickName = document.getString("reviewNickName") ?: ""
                val reviewText = document.getString("reviewText") ?: ""
                val reviewValue = document.getDouble("reviewValue") ?: 0.0


                val reviewModel = ReviewModel().apply {
                    this.reviewDocumentId = document.id
                    this.reviewNickName = reviewNickName
                    this.reviewText = reviewText
                    this.reviewValue = reviewValue
                }

                resultList.add(reviewModel)
            }

            return resultList
        }

        // 글 삭제 시 그 리뷰도 삭제
        fun deleteBoardReview(boardDocumentId: String) {
            val db = FirebaseFirestore.getInstance()

            db.collection("ReviewData")
                .whereEqualTo("reviewBoardId", boardDocumentId)
                .get()
                .addOnSuccessListener { querySnapshot: QuerySnapshot ->
                    for (document in querySnapshot.documents) {
                        db.collection("ReviewData").document(document.id)
                            .delete()
                            .addOnSuccessListener {
                                Log.d("DeleteReview", "Document ${document.id} successfully deleted.")
                            }
                            .addOnFailureListener { e ->
                                Log.w("DeleteReview", "Error deleting document ${document.id}", e)
                            }
                    }
                }
                .addOnFailureListener { e ->
                    Log.w("DeleteReview", "Error getting documents", e)
                }
        }




        // 리뷰 데이터 저장
        suspend fun addReviewData(reviewModel: ReviewModel): Boolean {
            return withContext(Dispatchers.IO) {
                try {
                    val firestore = FirebaseFirestore.getInstance()
                    val collectionReference = firestore.collection("ReviewData")
                    val documentReference = collectionReference.add(reviewModel).await()
                    reviewModel.reviewDocumentId = documentReference.id
                    // 댓글 문서의 업데이트를 파이어베이스에 반영
                    documentReference.set(reviewModel).await()

                    true
                } catch (e: Exception) {
                    e.printStackTrace()
                    false
                }
            }
        }

        // 리뷰 가능한 글 목록을 가져오는 메서드
        suspend fun gettingAllList(userDocumentID: String): MutableList<HomeModel> {
            val firestore = FirebaseFirestore.getInstance()
            val resultList = mutableListOf<HomeModel>()

            val userSnapshot = firestore.collection("UserData").document(userDocumentID).get().await()
            val possibleReviewList = userSnapshot.get("userPossibleReviewList") as? List<String> ?: return resultList

            for (homeDocId in possibleReviewList) {
                val homeSnapshot = firestore.collection("HomeData").document(homeDocId).get().await()
                if (homeSnapshot.exists()) {
                    val homeVO = homeSnapshot.toObject(HomeVO::class.java)
                    val homeModel = homeVO?.toHomeModel(homeSnapshot.id)  // 문서 ID 포함
                    if (homeModel != null) {
                        resultList.add(homeModel)
                    }
                }
            }

            return resultList
        }

        // 작성 리뷰
        suspend fun gettingAllList2(userName: String): MutableList<CombinedModel> {
            val firestore = FirebaseFirestore.getInstance()
            val resultList = mutableListOf<CombinedModel>()

            // 1. reviewNickName이 userDocumentID인 리뷰들 조회
            val reviewQuerySnapshot = firestore.collection("ReviewData")
                .whereEqualTo("reviewNickName", userName)
                .get()
                .await()

            for (reviewDoc in reviewQuerySnapshot.documents) {
                val reviewModel = reviewDoc.toObject(ReviewModel::class.java) ?: continue
                val boardDocumentId = reviewModel.reviewBoardId ?: continue

                // 2. HomeData에서 boardDocumentId와 일치하는 문서 조회
                val homeSnapshot = firestore.collection("HomeData").document(boardDocumentId).get().await()
                if (!homeSnapshot.exists()) continue

                val homeVO = homeSnapshot.toObject(HomeVO::class.java) ?: continue
                val homeModel = homeVO.toHomeModel(homeSnapshot.id)

                // 3. CombinedModel로 묶기
                resultList.add(CombinedModel(homeModel, reviewModel))
            }

            return resultList
        }


    }
}