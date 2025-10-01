package com.capstone.model

import com.capstone.firebase.vo.UserVO

class UserModel {
    // 유저 기본키 (Document ID)
    var userDocumentID = ""
    // 유저 아이디
    var userId: String  = ""
    // 유저 비밀번호
    var userPassword = ""
    // 유저 이름
    var userName = ""
    // 유저 전화번호
    var userPhoneNumber = ""
    // 유저가 지정한 지역
    var userLoc: String = ""
    // 자동 로그인 토큰
    var userAutoLoginToken = ""
    // 데이터가 저장된 시간 (TimeStamp, nano)
    var userTimeStamp = 0L
    // 찜 목록 (productDocumentID 리스트)
    var userWishList = mutableListOf<String>()
    // 포인트
    var userPoint = 0L
    // 포인트 내역
    var userPointList = mutableListOf<String>()
    // 리뷰 평점
    var userReview = 0.0
    // 작성 가능한 리뷰 문서 내역
    var userPossibleReviewList = mutableListOf<String>()

    fun toUserVO() : UserVO {
        val userVO = UserVO()
        userVO.userId = userId
        userVO.userPassword = userPassword
        userVO.userAutoLoginToken = userAutoLoginToken
        userVO.userName = userName
        userVO.userPhoneNumber = userPhoneNumber
        userVO.userTimeStamp = userTimeStamp
        userVO.userLoc = userLoc
        userVO.userPoint = userPoint
        userVO.userReview = userReview

        userVO.userWishList = userWishList.toMutableList()
        userVO.userPointList = userPointList.toMutableList()

        return userVO
    }
}