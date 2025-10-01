package com.capstone.ui

import android.content.DialogInterface
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentTipReadBinding
import com.capstone.databinding.RowCommentBinding
import com.capstone.databinding.RowTipReadImgBinding
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.model.ReplyModel
import com.capstone.firebase.service.BoardService
import com.capstone.firebase.service.CommentService
import com.capstone.util.ReplyState
import com.capstone.viewmodel.CommentViewModel
import com.capstone.viewmodel.RowTipReadImgViewModel
import com.capstone.viewmodel.TipReadViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.divider.MaterialDividerItemDecoration
import com.google.firebase.Timestamp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TipReadFragment(val mainFragment: MainFragment) : Fragment() {

    lateinit var fragmentTipReadBinding: FragmentTipReadBinding
    lateinit var shopActivity: ShopActivity

    // 현재 글의 문서 id를 담을 변수
    lateinit var boardDocumentId:String

    // 글 데이터를 담을 변수
    lateinit var boardModel: BoardModel

    // 이미지 RecyclerView를 구성하기 위해 사용할 Uri 리스트
    var recyclerViewList = MutableLiveData<MutableList<Uri>>()

    // 댓글 RecyclerView를 구성하기 위해 사용할 리스트
    var recyclerViewCommentList = mutableListOf<ReplyModel>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        fragmentTipReadBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_tip_read, container, false)
        fragmentTipReadBinding.tipReadViewModel = TipReadViewModel(this@TipReadFragment)
        fragmentTipReadBinding.lifecycleOwner = this@TipReadFragment

        shopActivity = activity as ShopActivity


        // arguments의 값을 변수에 담아주는 메서드를 호출한다
        gettingArguments()
        // 글 데이터를 가져와 보여주는 메서드를 호출한다
        settingBoardData()
        // 삭제, 수정 아이콘 클릭 메서드
        iconModDel()
        // 이미지 데이터를 가져와 RecyclerView를 갱신하는 메서드
        refreshRecyclerView()
        // 이미지 RecyclerView 구성 메서드 호출
        settingCartRecyclerView()


        setupRecyclerView()
        loadComments()

        return fragmentTipReadBinding.root
    }

    // 댓글 RecyclerView 구성 메서드
    fun setupRecyclerView() {
        fragmentTipReadBinding.recyclerViewBoardContents.adapter = CommentRecyclerViewAdapter()
        fragmentTipReadBinding.recyclerViewBoardContents.layoutManager = LinearLayoutManager(shopActivity)
        val deco = MaterialDividerItemDecoration(shopActivity, MaterialDividerItemDecoration.VERTICAL)
        // 구분선 색상 설정 (연한 회색으로 변경)
        deco.setDividerColor(ContextCompat.getColor(shopActivity, R.color.gray100))
        fragmentTipReadBinding.recyclerViewBoardContents.addItemDecoration(deco)
    }

    // 댓글 입력 버튼 누르면
    fun sendReplyView() {

            val commentText = fragmentTipReadBinding.editTextBoardContentsComment.text.toString()
            if (commentText.isNotEmpty()) {
                fragmentTipReadBinding.editTextBoardContentsComment.setText("")
                addComment(commentText)
            } else {
                Toast.makeText(context, "댓글을 입력해 주세요", Toast.LENGTH_SHORT).show()
            }

    }

    // 댓글 추가하기
    fun addComment(commentText: String) {
        fragmentTipReadBinding.apply {
            val commentNick = shopActivity.userName


            CoroutineScope(Dispatchers.IO).launch {
                val replyModel = ReplyModel().apply {
                    replyNickName = commentNick
                    replyText = commentText
                    replyBoardId = boardDocumentId
                    replyTimeStamp = System.currentTimeMillis()
                    replyState = ReplyState.REPLY_STATE_NORMAL
                }


                withContext(Dispatchers.Main) {

                    val result =
                        CommentService.addCommentData(replyModel, boardDocumentId)

                    if (result) {
                        Toast.makeText(context, "댓글이 추가되었습니다.", Toast.LENGTH_SHORT).show()
                        loadComments() // 댓글 추가 후 다시 데이터 로드
                    } else {
                        Toast.makeText(context, "댓글 추가에 실패했습니다.", Toast.LENGTH_SHORT).show()
                    }
                }

            }
        }
    }

    // 댓글 로드
    fun loadComments() {
        CoroutineScope(Dispatchers.Main).launch {
            val work1 = async(Dispatchers.IO) {
                CommentService.getComments(boardDocumentId) // 댓글 가져오는 서비스 호출
            }
            recyclerViewCommentList = work1.await().toMutableList()
            Log.d("CommentFragment", "Loaded comments: ${recyclerViewCommentList.size}")
            fragmentTipReadBinding.recyclerViewBoardContents.adapter?.notifyDataSetChanged()
        }
    }

    // 댓글 삭제 다이얼로그
    private fun showDeleteCommentDialog(commentId: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setMessage("댓글을 삭제하시겠습니까?")
            .setPositiveButton("삭제") { _, _ ->
                deleteComment(commentId)
            }
            .setNegativeButton("취소", null)
            .show()
    }

    // 댓글 삭제
    private fun deleteComment(commentId: String) {
        CoroutineScope(Dispatchers.IO).launch {

            val boardModel = BoardService.selectBoardDataOneById(boardDocumentId)

            val result = CommentService.deleteComment(commentId, boardModel)

            if (result) {
                withContext(Dispatchers.Main) {
                    loadComments()
                    Toast.makeText(context, "댓글이 삭제되었습니다.", Toast.LENGTH_SHORT).show()
                }
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "댓글 삭제에 실패했습니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    // 댓글 RecyclerView의 어뎁터
    inner class CommentRecyclerViewAdapter : RecyclerView.Adapter<CommentRecyclerViewAdapter.CommentViewHolder>() {
        inner class CommentViewHolder(val rowCommentBinding: RowCommentBinding) : RecyclerView.ViewHolder(rowCommentBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
            val rowCommentBinding = DataBindingUtil.inflate<RowCommentBinding>(
                layoutInflater, R.layout.row_comment, parent, false
            )
            rowCommentBinding.commentViewModel = CommentViewModel(this@TipReadFragment)
            rowCommentBinding.lifecycleOwner = this@TipReadFragment

            return CommentViewHolder(rowCommentBinding)
        }

        override fun getItemCount(): Int {
            return recyclerViewCommentList.size
            Log.d("CommentFragment", "RecyclerView size: ${recyclerViewCommentList.size}")

        }

        override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
            val replyModel = recyclerViewCommentList[position]

            holder.rowCommentBinding.commentViewModel?.textViewCommentUser?.value = recyclerViewCommentList[position].replyNickName
            holder.rowCommentBinding.commentViewModel?.textViewCommentText?.value = recyclerViewCommentList[position].replyText

            // 길게 누르면 삭제
            holder.rowCommentBinding.root.setOnLongClickListener {

                if (replyModel.replyNickName == shopActivity.userName) {
                    showDeleteCommentDialog(replyModel.replyDocumentId ?: "")
                } else {
                    Toast.makeText(context, "본인이 작성한 댓글만 삭제할 수 있습니다.", Toast.LENGTH_SHORT).show()
                }
                true
            }
        }
    }



    // 이미지 데이터를 가져와 RecyclerView를 갱신하는 메서드
    fun refreshRecyclerView() {
        CoroutineScope(Dispatchers.Main).launch {
            val work1 = async(Dispatchers.IO) {
                // productDocumentId와 일치하는 데이터 상세 사진 가져오기
                BoardService.gettingImageList(boardDocumentId)
            }
            recyclerViewList.postValue(work1.await().toMutableList())

            fragmentTipReadBinding.recyclerViewBoardContentsImages.adapter?.notifyDataSetChanged()
        }
    }

    // 이미지 RecyclerView 구성 메서드
    fun settingCartRecyclerView() {
        fragmentTipReadBinding.apply {
            recyclerViewBoardContentsImages.adapter = ProductImgRecyclerViewAdapter()
            recyclerViewBoardContentsImages.layoutManager = LinearLayoutManager(shopActivity)
        }
    }

    // 이미지 RecyclerView 어답터
    inner class ProductImgRecyclerViewAdapter :
        RecyclerView.Adapter<ProductImgRecyclerViewAdapter.ProductImgViewHolder>() {
        inner class ProductImgViewHolder(val rowTipReadImgBinding: RowTipReadImgBinding) :
            RecyclerView.ViewHolder(rowTipReadImgBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductImgViewHolder {
            val rowTipReadImgBinding =
                DataBindingUtil.inflate<RowTipReadImgBinding>(
                    layoutInflater,
                    R.layout.row_tip_read_img,
                    parent,
                    false
                )
            rowTipReadImgBinding.rowTipReadImgViewModel =
                RowTipReadImgViewModel(this@TipReadFragment)
            rowTipReadImgBinding.lifecycleOwner = this@TipReadFragment

            val productImgViewHolder = ProductImgViewHolder(rowTipReadImgBinding)

            return productImgViewHolder
        }

        override fun getItemCount(): Int {
            return recyclerViewList.value?.size ?: 0
        }

        override fun onBindViewHolder(holder: ProductImgViewHolder, position: Int) {
            val imageUri = recyclerViewList.value?.get(position)
            if (imageUri != null) {
                // URI를 ImageView에 설정
                shopActivity.showServiceImage(
                    imageUri,
                    holder.rowTipReadImgBinding.rowImageViewProductInfoImg
                )
            }
        }
    }

    // 이전 화면으로 돌아가는 메서드
    fun movePrevFragment(){
        mainFragment.removeFragment(ShopSubFragmentName.TIP_WRITE_FRAGMENT)
        mainFragment.removeFragment(ShopSubFragmentName.TIP_READ_FRAGMENT)
    }

    // arguments의 값을 변수에 담아준다.
    fun gettingArguments(){
        boardDocumentId = arguments?.getString("boardDocumentId")!!
    }

    // 글 데이터를 가져와 보여주는 메서드
    fun settingBoardData(){
        // 서버에서 데이터를 가져온다.
        CoroutineScope(Dispatchers.Main).launch {
            val work1 = async(Dispatchers.IO){
                BoardService.selectBoardDataOneById(boardDocumentId)
            }
            boardModel = work1.await()

            fragmentTipReadBinding.apply {

                val formattedDate = formatTimestampToDate(boardModel.boardTimeStamp)
                tipReadViewModel?.textFieldTipReadTime?.value = formattedDate
                tipReadViewModel?.textFieldTipReadName?.value = boardModel.boardWriterNickName
                tipReadViewModel?.textFieldTipReadTitle?.value = boardModel.boardTitle
                tipReadViewModel?.textFieldTipReadContent?.value = boardModel.boardText

                // 작성자와 로그인한 사람이 같으면 수정, 삭제 아이콘을 보기에 한다.
                if(boardModel.boardWriteId == shopActivity.userDocumentID){
                    imageViewBoardContentsEdit.isVisible = true
                    imageViewBoardContentsDelete.isVisible = true
                }else{
                    // 아니면 숨김
                    imageViewBoardContentsEdit.isVisible = false
                    imageViewBoardContentsDelete.isVisible = false
                }
            }
        }
    }


    // 타임스탬프 형식 yyyy-mm-dd로 변환
    fun formatTimestampToDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    // 삭제, 수정 아이콘 누르면
    fun iconModDel(){
        fragmentTipReadBinding.apply {
            // 수정 아이콘 클릭 시
            imageViewBoardContentsEdit.setOnClickListener{
                // 글의 문서 번호를 전달한다.
                val dataBundle = Bundle()
                dataBundle.putString("boardDocumentId", boardDocumentId)
                mainFragment.replaceFragment(ShopSubFragmentName.TIP_MODIFY_FRAGMENT, true, true, dataBundle)
            }

            // 삭제 아이콘 클릭 시
            imageViewBoardContentsDelete.setOnClickListener{
                val builder = MaterialAlertDialogBuilder(shopActivity)
                builder.setTitle("글 삭제")
                builder.setMessage("삭제시 복구할 수 없습니다")
                builder.setNegativeButton("취소", null)
                builder.setPositiveButton("삭제"){ dialogInterface: DialogInterface, i: Int ->
                    proBoardDelete()
                }
                builder.show()
            }
        }
    }

    // 글 삭제 처리 메서드
    fun proBoardDelete(){
        CoroutineScope(Dispatchers.Main).launch {

            // 글 정보를 삭제한다.
            val work2 = async(Dispatchers.IO){
                BoardService.deleteBoardData(boardDocumentId)
            }
            work2.join()

            // 글 목록 화면으로 이동한다.
            mainFragment.removeFragment(ShopSubFragmentName.TIP_READ_FRAGMENT)
        }
    }

}