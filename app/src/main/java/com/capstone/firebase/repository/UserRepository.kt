package com.capstone.firebase.repository

import com.capstone.firebase.vo.UserVO
import com.capstone.model.UserModel
import com.capstone.viewmodel.ChatViewModel
import com.capstone.viewmodel.ChattingViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class UserRepository {
    companion object {

        suspend fun getUser(user: UserModel): MutableList<UserModel> {
            val db = FirebaseFirestore.getInstance()
            val querySnapshot = db.collection("UserData")
                .whereEqualTo("userId", user.userId)
                .get().await()
            return querySnapshot.toObjects(UserModel::class.java)
        }


        suspend fun notifyUserChange() = withContext(Dispatchers.IO){
            val db = FirebaseFirestore.getInstance()
            db.collection("UserData")
                .addSnapshotListener { value, error ->
                    ChattingViewModel.userChangeState.value = true
                    ChatViewModel.receivingState.value = true
                }
        }






        // 사용자 정보를 추가하는 메서드
        fun addUserData(userVO: UserVO){
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("UserData")
            collectionReference.add(userVO)
        }

        // 사용자 아이디를 통해 사용자 데이터를 가져오는 메서드
        suspend fun selectUserDataByUserId(userId:String) : MutableList<UserVO>{
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("UserData")
            val result = collectionReference.whereEqualTo("userId", userId).get().await()
            val userVoList = result.toObjects(UserVO::class.java)
            return userVoList
        }

        // 사용자 문서 아이디를 통해 사용자 정보를 가져온다.
        suspend fun selectUserDataByUserDocumentIdOne(userDocumentId:String) : UserVO{
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("UserData")
            val result = collectionReference.document(userDocumentId).get().await()
            val userVO = result.toObject(UserVO::class.java)!!
            return userVO
        }

        // 사용자 이름을 통해 사용자 데이터를 가져오는 메서드
        suspend fun selectUserDataByUserName(userName:String) : MutableList<UserVO>{
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("UserData")
            val result = collectionReference.whereEqualTo("userName", userName).get().await()
            val userVoList = result.toObjects(UserVO::class.java)
            return userVoList
        }

        // 사용자 아이디와 동일한 사용자의 정보 하나를 반환하는 메서드
        suspend fun selectUserDataByUserIdOne(userId:String) : MutableMap<String, *>{
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("UserData")
            val result = collectionReference.whereEqualTo("userId", userId).get().await()
            val userVoList = result.toObjects(UserVO::class.java)

            val userMap = mutableMapOf(
                "user_document_id" to result.documents[0].id,
                "user_vo" to userVoList[0]
            )
            return userMap
        }

        // 사용자 정보 전체를 가져오는 메서드
        suspend fun selectUserDataAll() : MutableList<MutableMap<String, *>>{
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("UserData")
            val result = collectionReference.get().await()
            val userList = mutableListOf<MutableMap<String, *>>()
            result.forEach {
                val userMap = mutableMapOf(
                    "user_document_id" to it.id,
                    "user_vo" to it.toObject(UserVO::class.java)
                )
                userList.add(userMap)
            }
            return userList
        }


        // 자동 로그인 토큰값 갱신 메서드
        suspend fun updateUserAutoLoginToken(userDocumentId:String, newToken:String){
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("UserData")
            val documentReference = collectionReference.document(userDocumentId)
            val tokenMap = mapOf(
                "userAutoLoginToken" to newToken
            )
            documentReference.update(tokenMap).await()
        }

        // 자동 로그인 토큰 값으로 사용자 정보를 가져오는 메서드
        suspend fun selectUserDataByLoginToken(loginToken:String) : Map<String, *>?{
            val firestore = FirebaseFirestore.getInstance()
            val collectionReference = firestore.collection("UserData")
            val resultList = collectionReference.whereEqualTo("userAutoLoginToken", loginToken).get().await()
            val userVOList = resultList.toObjects(UserVO::class.java)
            if(userVOList.isEmpty()){
                return null
            } else {
                val userDocumentId = resultList.documents[0].id
                val returnMap = mapOf(
                    "userDocumentId" to userDocumentId,
                    "userVO" to userVOList[0]
                )
                return returnMap
            }
        }

        // 위시 가져오기
        suspend fun gettingWishListByUserID(userDocumentID: String): List<String> {
            val db = FirebaseFirestore.getInstance()
            //System.currentTimeMillis()
            // Step 1: User's wish list 가져오기
            val document = db.collection("UserData")
                .document(userDocumentID)
                .get()
                .await()
            val wishList = document.get("userWishList") as? MutableList<String> ?: emptyList()
            //System.currentTimeMillis()
            return wishList
        }

        // 위시 삭제
        suspend fun deleteUserWishList(userDocumentID: String, productDocumentID: String) {
            val db = FirebaseFirestore.getInstance()

            // Step 1: User's wish list 가져오기
            val document = db.collection("UserData")
                .document(userDocumentID)
                .get()
                .await()

            // Step 2: userWishList 필드 가져오기 (기존 값)
            val currentWishList = document.get("userWishList") as? MutableList<String> ?: mutableListOf()

            // Step 3: 제품 ID 삭제
            if (currentWishList.contains(productDocumentID)) {
                currentWishList.remove(productDocumentID)

                // Step 4: 업데이트된 wish list를 Firestore에 저장
                db.collection("UserData")
                    .document(userDocumentID)
                    .update("userWishList", currentWishList)
                    .await()
            }
        }

        // 위시 추가
        suspend fun addUserWishList(userDocumentID: String, productDocumentID: String) {
            val db = FirebaseFirestore.getInstance()

            // Step 1: User's wish list 가져오기
            val document = db.collection("UserData")
                .document(userDocumentID)
                .get()
                .await()

            // Step 2: userWishList 필드 가져오기 (기존 값)
            val currentWishList = document.get("userWishList") as? MutableList<String> ?: mutableListOf()

            // Step 3: 제품 ID를 리스트에 추가 (중복 방지)
            if (!currentWishList.contains(productDocumentID)) {
                currentWishList.add(productDocumentID)

                // Step 4: 업데이트된 wish list를 Firestore에 저장
                db.collection("UserData")
                    .document(userDocumentID)
                    .update("userWishList", currentWishList)
                    .await()
            }
        }
    }
}