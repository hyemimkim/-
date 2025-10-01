package com.capstone.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.capstone.activity.ShopActivity
import com.capstone.firebase.model.ChattingRoom
import com.capstone.firebase.model.Message
import com.capstone.firebase.repository.ChattingRoomRepository
import com.capstone.firebase.repository.UserRepository
import com.capstone.model.UserModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class ChattingViewModel(val shopActivity: ShopActivity) : ViewModel() {
    private val chattingRoomRepository = ChattingRoomRepository(shopActivity)
    private val userRepository = UserRepository()
    var sendingState = MutableLiveData<Int>()
    val chattingRoom = MutableLiveData<ChattingRoom>()
    val chattingRoomUserCounterpart = MutableLiveData<UserModel>()

    init {
        chattingRoom.value = ChattingRoom()
        chattingRoomUserCounterpart.value = UserModel()
    }

    fun sendMessage(
        userId: String,
        userCounterpartId: String,
        userCounterpartName: String,
        content: String,
        date: String
    ) = viewModelScope.launch {
        // apply를 사용하여 UserModel 객체 초기화
        val user = UserRepository.getUser(
            UserModel().apply {
                this.userId = userId
                this.userName = shopActivity.userName
            }
        )[0]

        val userCounterpart = UserModel().apply {
            this.userId = userCounterpartId
            this.userName = userCounterpartName
        }

        val message = Message(userId, content, date)

        val result = async {
            chattingRoomRepository.sendMessage(user, userCounterpart, message)
            SEND_MESSAGE_COMPLETE
        }

        sendingState.value = result.await()
    }

    fun getChattingList(userId: String, userCounterpartId: String) = viewModelScope.launch {
        val user = UserModel().apply { this.userId = userId }
        val userCounterpart = UserModel().apply { this.userId = userCounterpartId }

        val result = async {
            chattingRoom.value = chattingRoomRepository.getChattingRoom(user, userCounterpart)
            GET_MESSAGE_COMPLETE
        }

        sendingState.value = result.await()
    }

    fun getUser(userId: String) {
        viewModelScope.launch {
            // async와 apply를 사용하여 UserModel 객체 초기화
            val user = async {
                val model = UserModel().apply { this.userId = userId }
                UserRepository.getUser(model)[0]  // ✅ 이제 오류 없음
            }

            chattingRoomUserCounterpart.value = user.await()
        }
    }

    fun notifyNewMessage() = viewModelScope.launch {
        chattingRoomRepository.notifyNewMessage()
    }

    fun leaveChattingRoom(userId: String, userIdCounterpart: String) = viewModelScope.launch {
        val user = UserModel().apply { this.userId = userId }
        val userCounterpart = UserModel().apply { this.userId = userIdCounterpart }
        chattingRoomRepository.leaveChattingRoom(user, userCounterpart)
    }

    fun blockChattingRoom(userId: String, userCounterpartId: String, block: Boolean) = viewModelScope.launch {
        val user = UserModel().apply { this.userId = userId }
        val userCounterpart = UserModel().apply { this.userId = userCounterpartId }

        val result = async {
            chattingRoomRepository.blockChattingRoom(user, userCounterpart, block)
            SEND_MESSAGE_COMPLETE
        }

        sendingState.value = result.await()
    }

    fun notifyUserChange() = viewModelScope.launch {
        UserRepository.notifyUserChange()
    }

    companion object {
        const val SEND_MESSAGE_COMPLETE = 1
        const val GET_MESSAGE_COMPLETE = 2
        val receivingState = MutableLiveData<Boolean>()
        val userChangeState = MutableLiveData<Boolean>()
    }
}
