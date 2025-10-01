package com.capstone.firebase.repository

import com.capstone.activity.ShopActivity
import com.capstone.firebase.model.ChattingRoom
import com.capstone.firebase.model.Message
import com.capstone.model.UserModel
import com.capstone.util.ChattingRoomDataSource

class ChattingRoomRepository(private val shopActivity: ShopActivity) {
    private val chattingRoomDataSource = ChattingRoomDataSource(shopActivity)

    suspend fun getAllChattingRooms()
    = chattingRoomDataSource.getAllChattingRooms()

    suspend fun getChattingRooms(user: UserModel)
    = chattingRoomDataSource.getChattingRooms(user)

    suspend fun getChattingRoom(user: UserModel, userCounterpart: UserModel)
    = chattingRoomDataSource.getChattingRoom(user, userCounterpart)

    suspend fun addChattingRoom(chattingRoom: ChattingRoom)
    = chattingRoomDataSource.addChattingRoom(chattingRoom)

    suspend fun getMessages(user: UserModel, userCounterpart: UserModel)
    = chattingRoomDataSource.getMessages(user, userCounterpart)

    suspend fun sendMessage(user: UserModel, userCounterpart: UserModel, message: Message)
    = chattingRoomDataSource.sendMessage(user, userCounterpart, message)

    suspend fun notifyNewMessage()
    = chattingRoomDataSource.notifyNewMessage()

    suspend fun leaveChattingRoom(user: UserModel, userCounterpart: UserModel)
    = chattingRoomDataSource.leaveChattingRoom(user, userCounterpart)

    suspend fun blockChattingRoom(user: UserModel, userCounterpart: UserModel, block: Boolean)
    = chattingRoomDataSource.blockChattingRoom(user, userCounterpart, block)


    suspend fun deleteChattingRoom(user: UserModel)
    = chattingRoomDataSource.deleteChattingRoom(user)
}