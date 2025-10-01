package com.capstone.firebase.vo

import com.capstone.firebase.model.ReplyModel
import com.capstone.firebase.model.ReviewModel
import com.capstone.util.ReplyState
import com.capstone.util.ReviewState

class ReviewVO {


    // 리뷰 작성자 닉네임
    var reviewNickName = ""
    // 리뷰 평점
    var reviewValue = 0.0
    // 리뷰 내용
    var reviewText = ""
    // 리뷰가 달린 글 문서 id
    var reviewBoardId = ""
    // 리뷰가 달린 글 작성자 닉네임
    var reviewBoardName = ""
    // 시간
    var replyTimeStamp = ""
    // 상태
    var reviewState = 0

    fun toReviewModel(reviewDocumentId:String) : ReviewModel {
        val reviewModel = ReviewModel()
        reviewModel.reviewDocumentId = reviewDocumentId
        reviewModel.reviewNickName = reviewNickName
        reviewModel.reviewValue = reviewValue
        reviewModel.reviewBoardId = reviewBoardId
        reviewModel.replyTimeStamp = replyTimeStamp
        reviewModel.reviewBoardName = reviewBoardName

        when(reviewState){
            ReviewState.REVIEW_STATE_NORMAL.number -> {
                reviewModel.reviewState = ReviewState.REVIEW_STATE_NORMAL
            }
            ReviewState.REVIEW_STATE_DELETE.number -> {
                reviewModel.reviewState = ReviewState.REVIEW_STATE_DELETE
            }
        }
        return reviewModel
    }
}