package com.capstone.firebase.service

import android.net.Uri
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.model.HomeModel
import com.capstone.firebase.repository.BoardRepository
import com.capstone.firebase.repository.HomeRepository
import com.capstone.firebase.repository.UserRepository
import com.capstone.firebase.service.BoardService.Companion
import com.capstone.firebase.vo.HomeVO
import com.capstone.firebase.vo.UserVO
import com.capstone.util.HomeCategory
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class HomeService {

    companion object {

//        // 홈 글 목록을 가져오는 메서드
//        suspend fun gettingProductList(homeCategory: HomeCategory) : MutableList<HomeModel>{
//            // 상품 정보를 가져온다.
//            val homeList = mutableListOf<HomeModel>()
//            val resultList = HomeRepository.gettingProductList(homeCategory)
//
//            // 사용자 정보를 가져온다.
//            val userList = UserRepository.selectUserDataAll()
//            // 사용자 정보를 맵에 담는다.
//            val userMap = mutableMapOf<String, String>()
//            userList.forEach {
//                val userDocumentId = it["user_document_id"] as String
//                val userVO = it["user_vo"] as UserVO
//                userMap[userDocumentId] = userVO.userName
//            }
//
//            resultList.forEach {
//                val homeVO = it["homeVO"] as HomeVO
//                val documentId = it["documentId"] as String
//                val homeModel = homeVO.toHomeModel(documentId)
//                homeList.add(homeModel)
//            }
//
//            return homeList
//        }

        suspend fun gettingProductList(
            homeCategory: HomeCategory,
            currentUserDocumentId: String
        ): MutableList<HomeModel> {
            val firestore = FirebaseFirestore.getInstance()
            val homeCollection = firestore.collection("HomeData")
            val userCollection = firestore.collection("UserData")

            // 현재 사용자의 userLoc 가져오기
            val currentUserSnapshot = userCollection.document(currentUserDocumentId).get().await()
            val currentUserLoc = currentUserSnapshot.getString("userLoc") ?: return mutableListOf()

            // HomeData 가져오기
            val homeQuerySnapshot = if (homeCategory == HomeCategory.HOME_CATEGORY_DEFAULT) {
                homeCollection.orderBy("homeTimeStamp", Query.Direction.DESCENDING).get().await()
            } else {
                homeCollection.whereEqualTo("homeCategory", homeCategory.str)
                    .orderBy("homeTimeStamp", Query.Direction.DESCENDING)
                    .get().await()
            }

            val resultList = mutableListOf<HomeModel>()

            for (doc in homeQuerySnapshot) {
                val homeState = doc.getLong("homeTypeValue")?.toInt() ?: continue

                if (homeState == 1) {
                    // 상태가 1이면 무조건 포함
                    val homeVO = doc.toObject(HomeVO::class.java)
                    resultList.add(homeVO.toHomeModel(doc.id))
                } else if (homeState == 2) {
                    val homeSellerId = doc.getString("homeSeller") ?: continue

                    // 판매자의 userLoc 조회
                    val sellerSnapshot = userCollection.document(homeSellerId).get().await()
                    val sellerLoc = sellerSnapshot.getString("userLoc") ?: continue

                    if (sellerLoc == currentUserLoc) {
                        val homeVO = doc.toObject(HomeVO::class.java)
                        resultList.add(homeVO.toHomeModel(doc.id))
                    }
                }
            }

            return resultList
        }






        // 전체 글 정보를 가져오는 메서드
        suspend fun gettingAllList(userDocumentId: String) : MutableList<HomeModel>{
            // 상품 정보를 가져온다.
            val homeList = mutableListOf<HomeModel>()
            val resultList = HomeRepository.gettingAllList(userDocumentId)

            // 사용자 정보를 가져온다.
            val userList = UserRepository.selectUserDataAll()
            // 사용자 정보를 맵에 담는다.
            val userMap = mutableMapOf<String, String>()
            userList.forEach {
                val userDocumentId = it["user_document_id"] as String
                val userVO = it["user_vo"] as UserVO
                userMap[userDocumentId] = userVO.userName
            }

            resultList.forEach {
                val homeVO = it["homeVO"] as HomeVO
                val documentId = it["documentId"] as String
                val homeModel = homeVO.toHomeModel(documentId)
                homeList.add(homeModel)
            }

            return homeList
        }

        // 이미지 데이터를 가져온다.
        suspend fun gettingImage(imageFileName:String) : Uri {
            val imageUri = HomeRepository.gettingImage(imageFileName)
            return imageUri
        }

        // 이미지 데이터를 서버로 업로드 하는 메서드
        suspend fun uploadImage(sourceFilePath:String, serverFilePath:String){
            HomeRepository.uploadImage(sourceFilePath, serverFilePath)
        }

        // 글 데이터를 저장하는 메서드
        // 새롭게 추가된 문서의 id를 반환한다.
        suspend fun addBoardData(homeModel: HomeModel) : String{
            // VO 객체를 생성한다.
            val homeVO = homeModel.toHomeVO()
            // 저장한다.
            val documentId = HomeRepository.addBoardData(homeVO)
            return documentId
        }

        // 글 id받아서 이미지리스트 받아오기
        suspend fun gettingImageList(productDocumentId: String): List<Uri> {
            val documentSnapshot = HomeRepository.gettingImageList(productDocumentId)

            // Firestore에서 받은 문서가 null이 아니면 productSubImage 필드를 가져오기
            return if (documentSnapshot != null) {

                val subImageFileNames = documentSnapshot.get("homeSubImage") as? List<String> ?: emptyList()

                // 각 이미지 파일명에 대해 Firebase Storage에서 실제 이미지 URI를 가져오기
                subImageFileNames.map { fileName ->
                    // Firebase Storage에서 이미지 URI를 가져오는 함수 호출
                gettingImage(fileName)
                }// 이미지 URI를 가져오는 함수 호출
            } else {
                // 문서가 없으면 빈 리스트 반환
                emptyList()
            }
        }



        // 글의 문서 id를 통해 글 데이터를 가져온다.
        suspend fun selectBoardDataOneById(documentId:String) : HomeModel{
            // 글 데이터를 가져온다.
            val homeVO = HomeRepository.selectBoardDataOneById(documentId)
            // BoardModel객체를 생성한다.
            val homeModel = homeVO.toHomeModel(documentId)

            // 사용자 정보를 가져온다.
            val userVO = UserRepository.selectUserDataByUserDocumentIdOne(homeModel.homeSeller)
            val userModel = userVO.toUserModel(homeModel.homeSeller)
            // 닉네임을 담아준다.
            homeModel.homeName = userModel.userName

            return homeModel
        }

        // 서버에서 글을 삭제한다.
        suspend fun deleteBoardData(boardDocumentId:String){
            HomeRepository.deleteBoardData(boardDocumentId)
        }



        // 글정보를 수정하는 메서드
        suspend fun updateBoardData(homeModel: HomeModel){
            // vo 객체에 담아준다.
            val homeVO = homeModel.toHomeVO()
            // 수정하는 메서드를 호출한다.
            HomeRepository.updateBoardData(homeVO, homeModel.homeDocumentId)
        }

        // 글 하나의 정보를 가져오는 메서드
        suspend fun gettingProductOne(documentID:String) : HomeModel{
            val homeVO = HomeRepository.gettingProductOne(documentID)
            val homeModel = homeVO.toHomeModel(documentID)

            return homeModel
        }

    }
}