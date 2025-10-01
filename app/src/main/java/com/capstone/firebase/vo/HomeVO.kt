package com.capstone.firebase.vo

import com.capstone.firebase.model.HomeModel
import com.capstone.util.HomeState
import com.capstone.util.HomeType

class HomeVO {

    var homeTitle	= ""
    var homeContent = ""
    var homeCategory = ""
    var homePrice = 0
    var homeRating	= 0.0
    var homeMainImage = ""
    // var homeSubImage: List<String> = emptyList()
    var homeSubImage = mutableListOf<String?>()
    var homeReview= mutableListOf<String>()
    var homeSeller = ""
    var homeState = 0
    var homeRegisterDate	= ""
    var homeTimeStamp = 0L
    // 온라인. 오프라인 구분값
    var homeTypeValue = 0
    var homeName = ""

    fun toHomeModel(homeDocumentId:String) : HomeModel {
        val homeModel = HomeModel()

        homeModel.homeDocumentId = homeDocumentId
        homeModel.homeTitle = homeTitle
        homeModel.homeContent = homeContent
        homeModel.homePrice = homePrice
        homeModel.homeRating = homeRating
        homeModel.homeCategory = homeCategory
        homeModel.homeMainImage = homeMainImage
        homeModel.homeRegisterDate = homeRegisterDate
        homeModel.homeTimeStamp = homeTimeStamp
        homeModel.homeName = homeName


        when (homeState){
            HomeState.HOME_STATE_NORMAL.number -> homeModel.homeState = HomeState.HOME_STATE_NORMAL
            HomeState.HOME_STATE_DELETE.number -> homeModel.homeState = HomeState.HOME_STATE_DELETE
        }

        when(homeTypeValue){
            HomeType.HOME_TYPE_1.number -> homeModel.homeTypeValue = HomeType.HOME_TYPE_1
            HomeType.HOME_TYPE_2.number -> homeModel.homeTypeValue = HomeType.HOME_TYPE_2
        }

        homeModel.homeSubImage = mutableListOf()

        homeModel.homeReview = homeReview

        homeModel.homeSeller = homeSeller

        return homeModel
    }
}