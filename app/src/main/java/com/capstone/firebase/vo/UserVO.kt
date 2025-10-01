package com.capstone.firebase.vo

import com.capstone.model.UserModel


// 고객 VO
class UserVO {
    // 유저 아이디
    var userId = ""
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
    var userTimeStamp: Long = 0
    // 찜 목록 (productDocumentID 리스트)
    var userWishList = mutableListOf<String>()
    // 포인트
    var userPoint: Long = 0
    // 포인트 내역
    var userPointList = mutableListOf<String>()
    // 리뷰 평점
    var userReview: Double = 0.0
    // 작성 가능한 리뷰 글 문서 id
    var userPossibleReviewList = mutableListOf<String>()

    fun toUserModel(userDocumentId:String) : UserModel {
        val userModel = UserModel()

        userModel.userDocumentID = userDocumentId
        userModel.userId = userId
        userModel.userPassword = userPassword
        userModel.userAutoLoginToken = userAutoLoginToken
        userModel.userName = userName
        userModel.userTimeStamp = userTimeStamp
        userModel.userPhoneNumber = userPhoneNumber
        userModel.userLoc = userLoc
        userModel.userPoint = userPoint
        userModel.userReview = userReview

        userModel.userWishList = userWishList.toMutableList()
        userModel.userPointList = userPointList.toMutableList()
        userModel.userPossibleReviewList = userPossibleReviewList.toMutableList()

        return userModel
    }
}

