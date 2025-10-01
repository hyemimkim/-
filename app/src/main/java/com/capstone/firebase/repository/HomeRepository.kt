package com.capstone.firebase.repository

import android.net.Uri
import android.util.Log
import com.capstone.firebase.vo.BoardVO
import com.capstone.firebase.vo.HomeVO
import com.capstone.util.HomeCategory
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File

class HomeRepository {
    companion object {

        // 글 목록을 가져오는 메서드
        suspend fun gettingProductList(homeCategory: HomeCategory): MutableList<Map<String, *>> {
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("HomeData")
            val result = if (homeCategory == HomeCategory.HOME_CATEGORY_DEFAULT) {
                collectionReference.orderBy("homeTimeStamp", Query.Direction.DESCENDING).get()
                    .await()

            } else {
                collectionReference.whereEqualTo("homeCategory", homeCategory.str)
                    .orderBy("homeTimeStamp", Query.Direction.DESCENDING).get().await()

            }
            // 반환할 리스트
            val resultList = mutableListOf<Map<String, *>>()

            // 데이터의 수 만큼 반환한다.
            result.forEach {
                val map = mapOf(
                    // 제품의 Document Id
                    "documentId" to it.id,
                    // 데이터를 가지고 있는 객체
                    "homeVO" to it.toObject(HomeVO::class.java)
                )
                resultList.add(map)
            }


            return resultList
        }

        // 글 전체 목록을 가져오는 메서드
        // HomeRepository.gettingAllList() 수정
        suspend fun gettingAllList(userDocumentId: String): MutableList<Map<String, *>> {
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("HomeData")

            // 서버에서 whereEqualTo만 적용
            val result = collectionReference
                .whereEqualTo("homeSeller", userDocumentId)
                .get()
                .await()

            val resultList = mutableListOf<Map<String, *>>()

            result.forEach {
                val map = mapOf(
                    "documentId" to it.id,
                    "homeVO" to it.toObject(HomeVO::class.java)
                )
                resultList.add(map)
            }

            // 여기서 homeTimeStamp 내림차순 정렬
            val sortedList = resultList.sortedByDescending {
                (it["homeVO"] as HomeVO).homeTimeStamp
            }

            return sortedList.toMutableList()
        }




        // 이미지 데이터를 가져온다.
        suspend fun gettingImage(imageFileName: String): Uri {
            val storageReference = FirebaseStorage.getInstance().reference
            // 파일명을 지정하여 이미지 데이터를 가져온다.
            val childStorageReference = storageReference.child("image/$imageFileName")
            val imageUri = childStorageReference.downloadUrl.await()
            return imageUri
        }

        // 글 데이터를 저장하는 메서드
        // 새롭게 추가된 문서의 id를 반환한다.
        suspend fun addBoardData(homeVO: HomeVO) : String{
            val fireStore = FirebaseFirestore.getInstance()
            val collectionReference = fireStore.collection("HomeData")
            val documentReference = collectionReference.add(homeVO).await()
            return documentReference.id
        }

        // 이미지 데이터를 서버로 업로드 하는 메서드
        suspend fun uploadImage(sourceFilePath:String, serverFilePath:String){
            // 저장되어 있는 이미지의 경로
            val file = File(sourceFilePath)

            if (!file.exists()) {
                Log.e("Upload Error", "File does not exist at path: $sourceFilePath")
                return
            }

            val fileUri = Uri.fromFile(file)
            // 업로드 한다.
            val firebaseStorage = FirebaseStorage.getInstance()
            val childReference = firebaseStorage.reference.child("image/$serverFilePath")
            childReference.putFile(fileUri).await()
        }


        // 글 id 받아서 이미지 리스트 가져오기
        suspend fun gettingImageList(productDocumentId: String): DocumentSnapshot? {
            return withContext(Dispatchers.IO) {
                val db = FirebaseFirestore.getInstance()

                // Firestore에서 productDocumentId에 해당하는 문서를 가져옴
                val documentSnapshot = db.collection("HomeData")
                    .document(productDocumentId)  // productDocumentId에 해당하는 문서
                    .get()
                    .await()  // 비동기적으로 기다림

                // 문서가 존재하면 반환
                if (documentSnapshot.exists()) {
                    documentSnapshot
                } else {
                    // 문서가 없으면 null 반환
                    null
                }
            }
        }


        // 글의 문서 id를 통해 글 데이터를 가져온다.
        suspend fun selectBoardDataOneById(documentId:String) : HomeVO{
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("HomeData")
            val documentReference = collectionReference.document(documentId)
            val documentSnapShot = documentReference.get().await()
            val homeVO = documentSnapShot.toObject(HomeVO::class.java)!!
            return homeVO
        }

        // 서버에서 글을 삭제한다.
        suspend fun deleteBoardData(boardDocumentId:String){
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("HomeData")
            val documentReference = collectionReference.document(boardDocumentId)
            documentReference.delete().await()
        }


        // 글정보를 수정하는 메서드
        suspend fun updateBoardData(homeVO: HomeVO, homeDocumentId:String){
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("HomeData")
            val documentReference = collectionReference.document(homeDocumentId)

            // 수정할 데이터를 맵에 담는다
            // 데이터의 이름을 필드의 이름으로 해준다.
            val updateMap = mapOf(
                "homeTitle" to homeVO.homeTitle,
                "homeContent" to homeVO.homeContent,
                "homeTypeValue" to homeVO.homeTypeValue,
                "homeMainImage" to homeVO.homeMainImage,
                "homeSubImage" to homeVO.homeSubImage,
                "homeCategory" to homeVO.homeCategory,
                "homePrice" to homeVO.homePrice,
            )
            // 수정한다.
            documentReference.update(updateMap).await()
        }

        // 글 하나의 정보를 가져오는 메서드
        suspend fun gettingProductOne(documentID:String) : HomeVO{
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("HomeData")
            val documentReference = collectionReference.document(documentID)
            val documentSnapShot = documentReference.get().await()
            val homeVO = documentSnapShot.toObject(HomeVO::class.java)!!
            return homeVO
        }
    }

}