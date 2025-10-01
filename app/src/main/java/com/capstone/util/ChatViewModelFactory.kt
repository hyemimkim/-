package com.capstone.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.capstone.activity.ShopActivity
import com.capstone.viewmodel.ChatViewModel

class ChatViewModelFactory(private val shopActivity: ShopActivity) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            return ChatViewModel(shopActivity) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
