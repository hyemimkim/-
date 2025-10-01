package com.capstone.firebase.model

import com.capstone.firebase.vo.HomeVO
import com.capstone.util.HomeState
import com.capstone.util.HomeType

class HomeModel {

    // 문서 id
    var homeDocumentId = ""
    // 제목
    var homeTitle = ""
    // 내용
    var homeContent = ""
    // 카테고리
    var homeCategory = ""
    //  가격(포인트)
    var homePrice:Int = 0
    // 메인 이미지
    var homeMainImage = ""
    // 서브 이미지
    var homeSubImage = mutableListOf<String?>()
    // 리뷰
    var homeReview= mutableListOf<String>()
    // 작성자
    var homeSeller = ""
    // 리뷰 평점
    var homeRating:Double = 0.0
    // 상태
    var homeState = HomeState.HOME_STATE_NORMAL
    // 등록일
    var homeRegisterDate= ""
    var homeTimeStamp = 0L
    var homeName = ""

   var homeTypeValue = HomeType.HOME_TYPE_1

    fun toHomeVO() : HomeVO {
        val homeVO = HomeVO()
        homeVO.homeTitle = homeTitle
        homeVO.homeContent = homeContent
        homeVO.homeCategory = homeCategory
        homeVO.homePrice = homePrice
        homeVO.homeRating = homeRating
        homeVO.homeMainImage = homeMainImage
        homeVO.homeState = homeState.number
        homeVO.homeRegisterDate = homeRegisterDate
        homeVO.homeTimeStamp = homeTimeStamp
        homeVO.homeTypeValue = homeTypeValue.number
        homeVO.homeName = homeName

        homeVO.homeSubImage = homeSubImage
        homeVO.homeReview = homeReview
        homeVO.homeSeller = homeSeller

        return homeVO
    }
}