package com.capstone.util

import android.util.Log
import com.capstone.activity.ShopActivity
import com.capstone.firebase.model.ChattingRoom
import com.capstone.firebase.model.Message
import com.capstone.model.UserModel
import com.capstone.viewmodel.ChatViewModel
import com.capstone.viewmodel.ChattingViewModel
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext


class ChattingRoomDataSource(private val shopActivity: ShopActivity) {
    private val db = Firebase.firestore



    // 전체 채팅방
    suspend fun getAllChattingRooms(): MutableList<ChattingRoom> {
        val querySnapshot = db.collection("chattingRooms").get().await()
        return querySnapshot.toObjects(ChattingRoom::class.java)
    }

    // 유저 본인이 소속된 모든 채팅방
    suspend fun getChattingRooms(user: UserModel): MutableList<ChattingRoom> {
        val querySnapshot = db.collection("chattingRooms")
            .whereEqualTo("chattingRoomUserId", user.userId)
            .get().await()
        return querySnapshot.toObjects(ChattingRoom::class.java)
    }

    // 두 명의 유저가 소속된 채팅방
    suspend fun getChattingRoom(user: UserModel, userCounterpart: UserModel): ChattingRoom {
        val chattingRoomList = getChattingRooms(user)
        var chattingRoomResult = ChattingRoom()

        for(chattingRoom in chattingRoomList){
            if(chattingRoom.chattingRoomUserId == user.userId
                && chattingRoom.chattingRoomUserIdCounterpart == userCounterpart.userId) {
                chattingRoomResult = chattingRoom
                break
            }
        }

        return chattingRoomResult
    }

    suspend fun isChattingRoomExist(user: UserModel, userCounterpart: UserModel): Boolean {
        val chattingRoomList = getChattingRooms(user)
        var chattingRoomResult = false

        for(chattingRoom in chattingRoomList){
            if(chattingRoom.chattingRoomUserId == user.userId
                && chattingRoom.chattingRoomUserIdCounterpart == userCounterpart.userId) {
                chattingRoomResult = true
                break
            }
        }

        return chattingRoomResult
    }

    suspend fun addChattingRoom(chattingRoom: ChattingRoom) = withContext(Dispatchers.IO){
        db.collection("chattingRooms").add(chattingRoom)
    }

    // 두 명의 유저가 소속된 채팅방의 메시지
    suspend fun getMessages(user: UserModel, userCounterpart: UserModel): ArrayList<Message>{
        return getChattingRoom(user, userCounterpart).chattingRoomMessages
    }

    // 메시지 데이터 베이스 저장
    suspend fun sendMessage(user: UserModel, userCounterpart: UserModel, message: Message) = withContext(Dispatchers.IO){
        // 발송 유저의 데이터 베이스 저장
        val messageList = getMessages(user, userCounterpart)
        messageList.add(message)
        db.collection("chattingRooms")
            .whereEqualTo("chattingRoomUserId", user.userId)
            .whereEqualTo("chattingRoomUserIdCounterpart", userCounterpart.userId)
            .get()
            .addOnSuccessListener {
                if(it.documents.size != 0){
                    val filePath = it.documents[0].reference.path
                    db.document(filePath).update("chattingRoomMessages", messageList)
                }
                else {
                    val newChattingRoom = ChattingRoom(user.userId, userCounterpart.userId)
                    newChattingRoom.chattingRoomMessages.add(message)
                    db.collection("chattingRooms").add(newChattingRoom)
                }
            }

        // 상대 유저의 데이터 베이스 저장
        val messageListCounterpart = getMessages(userCounterpart, user)
        messageListCounterpart.add(message)
        db.collection("chattingRooms")
            .whereEqualTo("chattingRoomUserId", userCounterpart.userId)
            .whereEqualTo("chattingRoomUserIdCounterpart", user.userId)
            .get()
            .addOnSuccessListener {
                if(it.documents.size != 0){
                    val filePath = it.documents[0].reference.path
                    db.document(filePath).update("chattingRoomMessages", messageList)
                }
                else {
                    val newChattingRoom = ChattingRoom(userCounterpart.userId, user.userId)
                    newChattingRoom.chattingRoomMessages.add(message)
                    db.collection("chattingRooms").add(newChattingRoom)
                }
            }
    }

    suspend fun notifyNewMessage() = withContext(Dispatchers.IO){
        db.collection("chattingRooms")
            .whereEqualTo("chattingRoomUserId", shopActivity.userId)
            .addSnapshotListener { value, error ->
                Log.d("chatting", "수신 데이터 소스")
                ChattingViewModel.receivingState.value = true
                ChatViewModel.receivingState.value = true
            }
    }

    suspend fun leaveChattingRoom(user: UserModel, userCounterpart: UserModel) = withContext(Dispatchers.IO){
        db.collection("chattingRooms")
            .whereEqualTo("chattingRoomUserId", user.userId)
            .whereEqualTo("chattingRoomUserIdCounterpart", userCounterpart.userId)
            .get()
            .addOnSuccessListener {
                val filePath = it.documents[0].reference.path
                db.document(filePath).delete()
            }
    }

//    suspend fun blockChattingRoom(user: UserModel, userCounterpart: UserModel, block: Boolean) = withContext(Dispatchers.IO){
//        // 발송 유저의 데이터 베이스 저장
//        db.collection("chattingRooms")
//            .whereEqualTo("chattingRoomUserId", user.userId)
//            .whereEqualTo("chattingRoomUserIdCounterpart", userCounterpart.userId)
//            .get()
//            .addOnSuccessListener {
//                if(it.documents.size != 0){
//                    val filePath = it.documents[0].reference.path
//                    db.document(filePath).update("chattingRoomBlock", block)
//                }
//            }
//
//        // 상대 유저의 데이터 베이스 저장
//        db.collection("chattingRooms")
//            .whereEqualTo("chattingRoomUserId", userCounterpart.userId)
//            .whereEqualTo("chattingRoomUserIdCounterpart", user.userId)
//            .get()
//            .addOnSuccessListener {
//                if(it.documents.size != 0){
//                    val filePath = it.documents[0].reference.path
//                    db.document(filePath).update("chattingRoomBlock", block)
//                }
//            }
//    }



    suspend fun blockChattingRoom(user: UserModel, userCounterpart: UserModel, block: Boolean) = withContext(Dispatchers.IO) {
        try {
            Log.d("blockChatRepo", "차단 시작")

            val result1 = db.collection("chattingRooms")
                .whereEqualTo("chattingRoomUserId", user.userId)
                .whereEqualTo("chattingRoomUserIdCounterpart", userCounterpart.userId)
                .get()
                .await()

            Log.d("blockChatRepo", "첫 쿼리 결과 수: ${result1.size()}")

            if (result1.documents.isNotEmpty()) {
                val docRef = result1.documents[0].reference
                docRef.update("chattingRoomBlock", block).await()
                Log.d("blockChatRepo", "첫 문서 업데이트 완료")
            }

            val result2 = db.collection("chattingRooms")
                .whereEqualTo("chattingRoomUserId", userCounterpart.userId)
                .whereEqualTo("chattingRoomUserIdCounterpart", user.userId)
                .get()
                .await()

            Log.d("blockChatRepo", "두 번째 쿼리 결과 수: ${result2.size()}")

            if (result2.documents.isNotEmpty()) {
                val docRef = result2.documents[0].reference
                docRef.update("chattingRoomBlock", block).await()
                Log.d("blockChatRepo", "두 번째 문서 업데이트 완료")
            }else{

            }

        } catch (e: Exception) {
            Log.e("blockChatRepo", "Repository 오류 발생: ${e.message}", e)
        }
    }








    suspend fun deleteChattingRoom(user: UserModel) = withContext(Dispatchers.IO){
        db.collection("chattingRooms")
            .whereEqualTo("chattingRoomUserId", user.userId)
            .get()
            .addOnSuccessListener {
                if(it.documents.size != 0){
                    for(document in it.documents){
                        db.document(document.reference.path).delete()
                    }
                }
            }

        db.collection("chattingRooms")
            .whereEqualTo("chattingRoomUserIdCounterpart", user.userId)
            .get()
            .addOnSuccessListener {
                if(it.documents.size != 0){
                    for(document in it.documents){
                        db.document(document.reference.path).delete()
                    }
                }
            }
    }
}