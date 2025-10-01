package com.capstone.viewmodel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.capstone.activity.ShopActivity
import com.capstone.firebase.model.ChattingRoom
import com.capstone.firebase.repository.ChattingRoomRepository
import com.capstone.firebase.repository.UserRepository
import com.capstone.model.UserModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch


class ChatViewModel(private val shopActivity: ShopActivity) : ViewModel(){

    private val chattingRoomRepository = ChattingRoomRepository(shopActivity)
    private val userRepository = UserRepository()

    val chattingList = MutableLiveData<ArrayList<ChattingRoom>>()
    var chattingRoomUserCounterpartList = MutableLiveData<ArrayList<UserModel>>()

    init {
        chattingList.value = ArrayList()
        chattingRoomUserCounterpartList.value = ArrayList()
    }

    fun getChattingList(){
        viewModelScope.launch  {
            val userModel = UserModel().apply{
                userId = shopActivity.userId
        }
            chattingList.value = ArrayList(chattingRoomRepository.getChattingRooms(userModel))

            Log.d("ChatViewModel", "채팅방 불러옴: ${(chattingRoomRepository.getChattingRooms(userModel).size)}개")


        }
    }

    fun notifyNewMessage()
            = viewModelScope.launch{
        chattingRoomRepository.notifyNewMessage()
    }

    fun leaveChattingRoom(userId: String, userIdCounterpart: String)
            = viewModelScope.launch {
        val user = UserModel().apply { this.userId = userId }
        val userCounterpart = UserModel().apply { this.userId = userIdCounterpart }
        chattingRoomRepository.leaveChattingRoom(user, userCounterpart)

    }

    fun getUserList(chattingList: MutableLiveData<ArrayList<ChattingRoom>>){
        viewModelScope.launch {
            val userList = ArrayList<UserModel>()
            for (chattingRoom in chattingList.value!!) {
                val user = async {
                    val model = UserModel().apply {
                        userId = chattingRoom.chattingRoomUserIdCounterpart
                    }
                    UserRepository.getUser(model)[0]
                }
                userList.add(user.await())
            }
            chattingRoomUserCounterpartList.value = userList

        }
    }

    companion object {
        var receivingState = MutableLiveData<Boolean>()
    }
}