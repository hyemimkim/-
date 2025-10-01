package com.capstone.firebase.service

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import com.capstone.firebase.repository.UserRepository
import com.capstone.firebase.vo.UserVO
import com.capstone.model.UserModel
import com.capstone.util.LoginResult
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserService {
    companion object {
        // 기부 글 삭제하면 위시도 삭제
        fun deleteBoardWish(boardDocumentId: String) {
            val firestore = FirebaseFirestore.getInstance()

            firestore.collection("UserData")
                .get()
                .addOnSuccessListener { result ->
                    for (document in result) {
                        val userId = document.id
                        val userPointList = document.get("userPointList") as? ArrayList<String> ?: arrayListOf()

                        if (userPointList.contains(boardDocumentId)) {
                            // boardDocumentId 제거
                            userPointList.removeAll { it == boardDocumentId }

                            // 업데이트
                            firestore.collection("UserData")
                                .document(userId)
                                .update("userPointList", userPointList)
                                .addOnSuccessListener {
                                    Log.d("deleteBoardWish", "userPointList updated for user: $userId")
                                }
                                .addOnFailureListener { e ->
                                    Log.e("deleteBoardWish", "Failed to update for user: $userId", e)
                                }
                        }
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("deleteBoardWish", "Failed to get UserData documents", e)
                }
        }


        // 포인트 정보 가져오기
        suspend fun selectUserPointList(documentId: String): List<String> {
            return try {
                val documentSnapshot = FirebaseFirestore.getInstance()
                    .collection("UserData")
                    .document(documentId)
                    .get()
                    .await()

                // userPointList 필드만 가져오기
                val pointList = documentSnapshot.toObject(UserModel::class.java)?.userPointList

                pointList ?: emptyList()
            } catch (e: Exception) {
                Log.e("UserService", "Error fetching userPointList: ${e.message}")
                emptyList()
            }
        }


        // 사용자 정보를 추가하는 메서드
        fun addUserData(userModel: UserModel){
            // 데이터를 VO에 담아준다.
            val userVO = userModel.toUserVO()
            // 저장하는 메서드를 호출한다.
            UserRepository.addUserData(userVO)
        }

        // 가입하려는 아이디가 존재하는지 확인하는 메서드
        suspend fun checkJoinUserId(userId:String) : Boolean{
            // 아이디를 통해 사용자 정보를 가져온다.
            val userVoList = UserRepository.selectUserDataByUserId(userId)
            // 가져온 데이터가 있다면
            if(userVoList.isNotEmpty()){
                return false
            }
            // 가져온 데이터가 없다면
            else {
                return true
            }
        }

        // 사용자 문서 아이디를 통해 사용자 정보를 가져온다.
        suspend fun selectUserDataByUserDocumentIdOne(userDocumentId:String) : UserModel{
            val userVO = UserRepository.selectUserDataByUserDocumentIdOne(userDocumentId)
            val userModel = userVO.toUserModel(userDocumentId)
            return userModel
        }



        // 가입하려는 이름이 존재하는지 확인하는 메서드
        suspend fun checkJoinUserName(userName:String) : Boolean{
            // 아이디를 통해 사용자 정보를 가져온다.
            val userVoList = UserRepository.selectUserDataByUserName(userName)
            // 가져온 데이터가 있다면
            if(userVoList.isNotEmpty()){
                return false
            }
            // 가져온 데이터가 없다면
            else {
                return true
            }
        }

        // 사용자 아이디를 통해 문서 id와 사용자 정보를 가져온다.
        // 사용자 아이디와 동일한 사용자의 정보 하나를 반환하는 메서드
        suspend fun selectUserDataByUserIdOne(userId:String) : UserModel {
            val tempMap = UserRepository.selectUserDataByUserIdOne(userId)
            val loginUserVo = tempMap["user_vo"] as UserVO
            val loginUserDocumentId = tempMap["user_document_id"] as String

            val loginUserModel = loginUserVo.toUserModel(loginUserDocumentId)

            return loginUserModel
        }


        // 자동 로그인 토큰값 갱신 메서드
        suspend fun updateUserAutoLoginToken(context: Context, userDocumentId:String){
            // 새로운 토큰 값 발행
            val newToken = "${userDocumentId}${System.nanoTime()}"
            // SharedPreference 에 저장
            val pref = context.getSharedPreferences("LoginToken", Context.MODE_PRIVATE)
            pref.edit {
                putString("token", newToken)
            }
            // 서버에 저장
            UserRepository.updateUserAutoLoginToken(userDocumentId, newToken)
        }

        // 자동 로그인 토큰 값으로 사용자 정보를 가져오는 메서드
        suspend fun selectUserDataByLoginToken(loginToken:String) : UserModel?{
            val loginMap = UserRepository.selectUserDataByLoginToken(loginToken)
            if(loginMap == null){
                return null
            } else {
                val userDocumentId = loginMap["userDocumentId"] as String
                val userVO = loginMap["userVO"] as UserVO

                val userModel = userVO.toUserModel(userDocumentId)
                return userModel
            }
        }

        // 로그인 처리 메서드
        suspend fun checkLogin(loginUserId:String, loginUserPw:String) : LoginResult {
            // 로그인 결과
            var result = LoginResult.LOGIN_RESULT_SUCCESS

            // 입력한 아이디로 사용자 정보를 가져온다.
            val userVoList = UserRepository.selectUserDataByUserId(loginUserId)
            // 가져온 사용자 정보가 없다면
            if(userVoList.isEmpty()){
                result = LoginResult.LOGIN_RESULT_ID_NOT_EXIST
            } else {
                if(loginUserPw != userVoList[0].userPassword){
                    // 비밀번호가 다르다면
                    result = LoginResult.LOGIN_RESULT_PASSWORD_INCORRECT
                }
            }
            return result
        }


        // 유저의 위시리스트 가져오기
        suspend fun gettingWishListByUserID(userDocumentID: String): MutableList<String> {
            val userWishList = UserRepository.gettingWishListByUserID(userDocumentID)

            return userWishList.toMutableList()
        }

        // 위시 삭제
        suspend fun deleteUserWishList(userDocumentID: String, productDocumentID: String) {
            UserRepository.deleteUserWishList(userDocumentID,productDocumentID)
        }

        // 위시 추가
        suspend fun addUserWishList(userDocumentID: String, productDocumentID: String) {
            UserRepository.addUserWishList(userDocumentID,productDocumentID)
        }

        // 지역 추가하기
        suspend fun addBoardData(userModel: UserModel) {
            val db = FirebaseFirestore.getInstance()

            val docRef = db.collection("UserData")
                .document(userModel.userDocumentID!!) // 문서 ID로 직접 접근

            docRef.update("userLoc", userModel.userLoc)
                .await()
        }



    }
}