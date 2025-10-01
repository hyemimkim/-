package com.capstone.viewmodel

import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.MutableLiveData
import com.capstone.ui.TipReadFragment

class CommentViewModel(val tipReadFragment: TipReadFragment) : ViewModel() {

    var textViewCommentUser = MutableLiveData("")
    var textViewCommentText = MutableLiveData("")
}
