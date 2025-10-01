package com.capstone.ui

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentTipWriteBinding
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.service.BoardService
import com.capstone.viewmodel.TipWriteViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch


class TipWriteFragment(val mainFragment: MainFragment)  : Fragment() {


    lateinit var fragmentTipWriteBinding: FragmentTipWriteBinding
    lateinit var shopActivity: ShopActivity


    // 이미지 URL을 저장할 리스트
    var images = mutableListOf<String?>()



    // 갤러리, 카메라 선택
    companion object {
        const val REQUEST_IMAGE_PICK = 1
        const val REQUEST_CAMERA_CAPTURE = 2
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        fragmentTipWriteBinding = DataBindingUtil.inflate(layoutInflater, R.layout.fragment_tip_write, container, false)
        fragmentTipWriteBinding.tipWriteViewModel = TipWriteViewModel(this@TipWriteFragment)
        fragmentTipWriteBinding.lifecycleOwner = this@TipWriteFragment

        shopActivity = activity as ShopActivity

        // 카메라나 앨범에서 이미지를 가져왔는지 체크
        fragmentTipWriteBinding.imageButtonBoardWrite.setOnClickListener {
            showImagePickerDialog()
        }


        // 이미지 삭제 이벤트 핸들러
        fragmentTipWriteBinding.imageView1BoardWriteDelete.setOnClickListener {
            // 이미지뷰 초기화
            //fragmentTipWriteBinding.imageView1BoardWrite.setImageDrawable(null)

            // 이미지 URL 목록에서 제거
            if (images.size >= 1) {
                images.removeAt(0)
                updateImageViews()
            }
        }

        fragmentTipWriteBinding.imageView2BoardWriteDelete.setOnClickListener {
            //fragmentTipWriteBinding.imageView2BoardWrite.setImageDrawable(null)
            if (images.size >= 2) {
                images.removeAt(1)
                updateImageViews()
            }
        }

        fragmentTipWriteBinding.imageView3BoardWriteDelete.setOnClickListener {
            //fragmentTipWriteBinding.imageView3BoardWrite.setImageDrawable(null)
            if (images.size >= 3) {
                images.removeAt(2)
                updateImageViews()
            }
        }


        return fragmentTipWriteBinding.root
    }

    // 카메라나 갤러리 선택 다이얼로그 보여주기
    private fun showImagePickerDialog() {
        val options = arrayOf("갤러리", "카메라")
        val builder = AlertDialog.Builder(shopActivity)
        builder.setTitle("이미지 선택")
        builder.setItems(options) { _, which ->
            when (which) {
                0 -> openGallery()  // 갤러리
                1 -> openCamera()   // 카메라
            }
        }
        builder.show()
    }

    // 갤러리 열기
    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, REQUEST_IMAGE_PICK)
    }

    // 카메라 열기
    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, REQUEST_CAMERA_CAPTURE)
    }

    // 이미지를 `ImageView`에 순차적으로 추가하는 함수
    private fun displayImage(imageUri: Uri) {
        if (images.size < 3) {
            images.add(imageUri.toString())
            updateImageViews()
        }
    }

    private fun updateImageViews() {
        // 모두 초기화
        fragmentTipWriteBinding.imageView1BoardWrite.setImageDrawable(null)
        fragmentTipWriteBinding.imageView2BoardWrite.setImageDrawable(null)
        fragmentTipWriteBinding.imageView3BoardWrite.setImageDrawable(null)

        // 이미지 리스트에 따라 다시 설정
        if (images.size >= 1) {
            fragmentTipWriteBinding.imageView1BoardWrite.setImageURI(Uri.parse(images[0]))
        }
        if (images.size >= 2) {
            fragmentTipWriteBinding.imageView2BoardWrite.setImageURI(Uri.parse(images[1]))
        }
        if (images.size >= 3) {
            fragmentTipWriteBinding.imageView3BoardWrite.setImageURI(Uri.parse(images[2]))
        }
    }

//    // 선택된 이미지뷰에 이미지를 표시
//    private fun updateImageViews() {
//        when (images.size) {
//            1 -> fragmentTipWriteBinding.imageView1BoardWrite.setImageURI(Uri.parse(images[0]))
//            2 -> fragmentTipWriteBinding.imageView2BoardWrite.setImageURI(Uri.parse(images[1]))
//            3 -> fragmentTipWriteBinding.imageView3BoardWrite.setImageURI(Uri.parse(images[2]))
//        }
//    }

    // 카메라나 갤러리에서 결과를 받기 위한 콜백 메서드
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && data != null) {
            when (requestCode) {
                REQUEST_IMAGE_PICK -> {
                    val imageUri: Uri = data.data!!
                    displayImage(imageUri)
                }
                REQUEST_CAMERA_CAPTURE -> {
                    val imageBitmap: Bitmap = data.extras?.get("data") as Bitmap
                    val imageUri = getImageUriFromBitmap(imageBitmap)
                    displayImage(imageUri)
                }
            }
        }
    }

    // 비트맵을 URI로 변환하는 함수
    private fun getImageUriFromBitmap(bitmap: Bitmap): Uri {
        val path = MediaStore.Images.Media.insertImage(shopActivity.contentResolver, bitmap, "TempImage", null)
        return Uri.parse(path)
    }



    // 팁 게시글 등록하기
    fun registerTip(){
        fragmentTipWriteBinding.apply {

            // 게시글 제목
            var boardTitle = tipWriteViewModel?.editTextBoardWriteTitleText?.value!!
            // 작성자 구분값
            var boardWriteId = shopActivity.userDocumentID
            // 게시글 내용
            var boardText = tipWriteViewModel?.editTextBoardWriteText?.value!!
            // 첨부 사진 파일 이름
            var boardImage = mutableListOf<String?>()
            // 시간
            var boardTimeStamp = System.currentTimeMillis()

            // 대표 사진 이름
            var boardImage2: String? = null

            if(boardTitle.isEmpty()){
                shopActivity.showMessageDialog("입력 오류", "제목을 입력해주세요", "확인"){
                     shopActivity.showSoftInput(editTextBoardWriteTitle)
                }
                return
            }

            if(boardText.isEmpty()){
                shopActivity.showMessageDialog("입력 오류", "내용을 입력해주세요", "확인"){
                    shopActivity.showSoftInput(editTextBoardWrite)
                }
                return
            }

            progressViewPagerProduct.visibility = View.VISIBLE

            // 업로드
            CoroutineScope(Dispatchers.Main).launch {

                for ((index, imageUriString) in images.withIndex()) {
                    val imageUri = Uri.parse(imageUriString)
                    val fileName = "image_${System.currentTimeMillis()}.jpg"

                    // ✅ 첫 번째 이미지를 대표 사진 이름으로 설정
                    if (index == 0) {
                        boardImage2 = fileName
                    }

                    boardImage.add(fileName)

                    // ImageView에 이미지를 설정한 후, saveImageView 메서드를 호출하여 파일로 저장
                    when (index) {
                        0 -> {
                            fragmentTipWriteBinding.imageView1BoardWrite.setImageURI(imageUri)
                            shopActivity.saveImageView(fragmentTipWriteBinding.imageView1BoardWrite)  // 첫 번째 이미지 저장
                        }
                        1 -> {
                            fragmentTipWriteBinding.imageView2BoardWrite.setImageURI(imageUri)
                            shopActivity.saveImageView(fragmentTipWriteBinding.imageView2BoardWrite)  // 두 번째 이미지 저장
                        }
                        2 -> {
                            fragmentTipWriteBinding.imageView3BoardWrite.setImageURI(imageUri)
                            shopActivity.saveImageView(fragmentTipWriteBinding.imageView3BoardWrite)  // 세 번째 이미지 저장
                        }
                    }

                    val work = async(Dispatchers.IO) {
                        BoardService.uploadImage("${shopActivity.filePath}/uploadTemp.jpg", fileName)
                    }
                    work.await()
                }

                // 서버에 저장할 글 데이터
                val boardModel = BoardModel()
                boardModel.boardTitle = boardTitle
                boardModel.boardWriteId = boardWriteId
                boardModel.boardText = boardText
                boardModel.boardImage = boardImage
                boardModel.boardTimeStamp = boardTimeStamp
                boardModel.boardMainImage = boardImage2.toString()

                // 저장한다.
                val work2 = async(Dispatchers.IO){
                    BoardService.addBoardData(boardModel)
                }
                val documentId = work2.await()

                progressViewPagerProduct.visibility = View.GONE
                // Log.d("test100", documentId)
                // 글을 보는 화면으로 이동한다.
                // 문서의 아이디를 전달한다.
                val dataBundle = Bundle()
                dataBundle.putString("boardDocumentId", documentId)
                mainFragment.replaceFragment(ShopSubFragmentName.TIP_READ_FRAGMENT, true, true, dataBundle)
            }
        }
    }


    // 이전 화면으로 돌아간다
    fun movePrevFragment(){
        mainFragment.removeFragment(ShopSubFragmentName.TIP_WRITE_FRAGMENT)
    }

}