package com.capstone.viewmodel

import android.widget.RatingBar
import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.capstone.ui.ReviewWriteFragment
import com.google.android.material.appbar.MaterialToolbar

class ReviewWriteViewModel(val reviewWriteFragment: ReviewWriteFragment) : ViewModel() {

    companion object {
        // BindingAdapter for MaterialToolbar navigation click
        @JvmStatic
        @BindingAdapter("onNavigationClickWriteProductReview")
        fun onNavigationClickWriteProductReview(
            materialToolbar: MaterialToolbar,
            reviewWriteFragment: ReviewWriteFragment
        ) {
            materialToolbar.setNavigationOnClickListener {
                reviewWriteFragment.movePrevFragment()
            }
        }

        // BindingAdapter for RatingBar
        @JvmStatic
        @BindingAdapter("onRatingChanged")
        fun setOnRatingBarChangeListener(ratingBar: RatingBar, viewModel: ReviewWriteViewModel) {
            ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
                viewModel.ratingBarWriteProductReviewRate.value = rating
            }
        }
    }

    // LiveData for rating bar value
    val ratingBarWriteProductReviewRate = MutableLiveData<Float>()

    // LiveData for review content
    val textInputLayoutWriteProductReviewContentText = MutableLiveData("")

    // Save review button click handler
    fun buttonWriteProductReviewSaveReviewOnclick() {
        reviewWriteFragment.saveReview()
    }
}