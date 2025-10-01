package com.capstone.firebase.model

import com.capstone.firebase.vo.ReplyVO
import com.capstone.firebase.vo.ReviewVO
import com.capstone.util.ReplyState
import com.capstone.util.ReviewState

class ReviewModel {

    // 리뷰 문서 id
    var reviewDocumentId = ""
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
    var reviewState = ReviewState.REVIEW_STATE_NORMAL

    fun toReviewVO() : ReviewVO {
        val reviewVO = ReviewVO()

        reviewVO.reviewNickName = reviewNickName
        reviewVO.reviewText = reviewText
        reviewVO.reviewBoardId = reviewBoardId
        reviewVO.replyTimeStamp = replyTimeStamp
        reviewVO.reviewValue = reviewValue
        reviewVO.reviewState = reviewState.number
        reviewVO.reviewBoardName = reviewBoardName

        return reviewVO
    }
}