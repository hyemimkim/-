package com.capstone.ui

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentDonModifyBinding
import com.capstone.databinding.FragmentTipModifyBinding
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.model.HomeModel
import com.capstone.firebase.service.BoardService
import com.capstone.firebase.service.HomeService
import com.capstone.ui.TipModifyFragment.Companion
import com.capstone.viewmodel.DonModifyViewModel
import com.capstone.viewmodel.DonWriteViewModel
import com.capstone.viewmodel.TipModifyViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DonModifyFragment(val mainFragment: MainFragment)  : Fragment()  {


    lateinit var fragmentDonModifyBinding: FragmentDonModifyBinding
    lateinit var shopActivity: ShopActivity

    // 현재 글의 문서 id를 담을 변수
    lateinit var boardDocumentId:String

    // 서버에서 받아온 데이터를 담을 변수
    lateinit var homeModel: HomeModel

    var categoryName: String? = null

    // ViewModel 초기화
    private val donModifyViewModel: DonModifyViewModel by lazy {
        DonModifyViewModel(this@DonModifyFragment)
    }



    // 이미지 URL을 저장할 리스트
    var images = mutableListOf<String?>()

    var originalImageUrls = mutableListOf<String?>()


    // 삭제된 이미지를 추적할 리스트
    var deletedImages = mutableListOf<String>()


    // 갤러리, 카메라 선택
    companion object {
        const val REQUEST_IMAGE_PICK = 1
        const val REQUEST_CAMERA_CAPTURE = 2
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        categoryName = arguments?.getString("categoryName")


        fragmentDonModifyBinding = DataBindingUtil.inflate(layoutInflater, R.layout.fragment_don_modify, container, false)
        fragmentDonModifyBinding.donModifyViewModel = DonModifyViewModel(this@DonModifyFragment)
        fragmentDonModifyBinding.lifecycleOwner = this@DonModifyFragment

        shopActivity = activity as ShopActivity

        // 카메라나 앨범에서 이미지를 가져왔는지 체크
        fragmentDonModifyBinding.imageButtonBoardWrite.setOnClickListener {
            showImagePickerDialog()
        }


        // 이미지 삭제 이벤트 핸들러
        fragmentDonModifyBinding.imageView1BoardWriteDelete.setOnClickListener {
            fragmentDonModifyBinding.imageView1BoardWrite.setImageDrawable(null)

            if (images.size >= 1) {
                // images.removeAt(0)

                val deletedImage = images.removeAt(0)
                if (deletedImage != null) {
                    deletedImages.add(deletedImage)
                }
                if (homeModel.homeSubImage.size >= 1) homeModel.homeSubImage.removeAt(0)

                updateImageView() // 이미지뷰 재배치
            }
        }

        fragmentDonModifyBinding.imageView2BoardWriteDelete.setOnClickListener {
            fragmentDonModifyBinding.imageView2BoardWrite.setImageDrawable(null)

            if (images.size >= 2) {
                // images.removeAt(1)
                val deletedImage = images.removeAt(1)
                if (deletedImage != null) {
                    deletedImages.add(deletedImage)
                }
                if (homeModel.homeSubImage.size >= 2) homeModel.homeSubImage.removeAt(1)
                updateImageView()
            }
        }

        fragmentDonModifyBinding.imageView3BoardWriteDelete.setOnClickListener {
            fragmentDonModifyBinding.imageView3BoardWrite.setImageDrawable(null)

            if (images.size >= 3) {

                val deletedImage = images.removeAt(2)
                if (deletedImage != null) {
                    deletedImages.add(deletedImage)
                }
                // images.removeAt(2)
                if (homeModel.homeSubImage.size >= 3) homeModel.homeSubImage.removeAt(2)
                updateImageView()
            }
        }


        // arguments의 값을 변수에 담아 주는 함수 호출
        gettingArguments()
        // Spinner 초기화
        setupCategorySpinner()
        // 저장된 데이터 가져오기
        settingBoardData()


        return fragmentDonModifyBinding.root
    }




    fun updateImageView() {
        val imageViews = listOf(
            fragmentDonModifyBinding.imageView1BoardWrite,
            fragmentDonModifyBinding.imageView2BoardWrite,
            fragmentDonModifyBinding.imageView3BoardWrite
        )

        imageViews.forEach { it.setImageDrawable(null) }

        images.forEachIndexed { index, uri ->
            imageViews[index].setImageURI(Uri.parse(uri))
        }
    }


    // arguments의 값을 변수에 담아준다.
    fun gettingArguments(){
        boardDocumentId = arguments?.getString("boardDocumentId")!!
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
        startActivityForResult(intent, TipModifyFragment.REQUEST_IMAGE_PICK)
    }

    // 카메라 열기
    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, TipModifyFragment.REQUEST_CAMERA_CAPTURE)
    }

    // 이미지를 `ImageView`에 순차적으로 추가하는 함수
    private fun displayImage(imageUri: Uri) {
        if (images.size < 3) {
            images.add(imageUri.toString())
            updateImageViews()
        }
    }

//    private fun updateImageViews() {
//        // 모두 초기화
//        fragmentDonModifyBinding.imageView1BoardWrite.setImageDrawable(null)
//        fragmentDonModifyBinding.imageView2BoardWrite.setImageDrawable(null)
//        fragmentDonModifyBinding.imageView3BoardWrite.setImageDrawable(null)
//
//        // 이미지 리스트에 따라 다시 설정
//        if (images.size >= 1) {
//            fragmentDonModifyBinding.imageView1BoardWrite.setImageURI(Uri.parse(images[0]))
//        }
//        if (images.size >= 2) {
//            fragmentDonModifyBinding.imageView2BoardWrite.setImageURI(Uri.parse(images[1]))
//        }
//        if (images.size >= 3) {
//            fragmentDonModifyBinding.imageView3BoardWrite.setImageURI(Uri.parse(images[2]))
//        }
//    }

    // 선택된 이미지뷰에 이미지를 표시
    private fun updateImageViews() {
        when (images.size) {
            1 -> fragmentDonModifyBinding.imageView1BoardWrite.setImageURI(Uri.parse(images[0]))
            2 -> fragmentDonModifyBinding.imageView2BoardWrite.setImageURI(Uri.parse(images[1]))
            3 -> fragmentDonModifyBinding.imageView3BoardWrite.setImageURI(Uri.parse(images[2]))
        }
    }

    // 카메라나 갤러리에서 결과를 받기 위한 콜백 메서드
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && data != null) {
            when (requestCode) {
                TipModifyFragment.REQUEST_IMAGE_PICK -> {
                    val imageUri: Uri = data.data!!
                    displayImage(imageUri)
                }
                TipModifyFragment.REQUEST_CAMERA_CAPTURE -> {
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


    // 저장된 데이터 가져오기
    fun settingBoardData() {
        // 서버에서 데이터를 가져온다.
        CoroutineScope(Dispatchers.Main).launch {
            val work1 = async(Dispatchers.IO) {
                HomeService.selectBoardDataOneById(boardDocumentId)
            }
            homeModel = work1.await()

            fragmentDonModifyBinding.apply {
                donModifyViewModel?.editTextBoardWriteTitleText?.value = homeModel.homeTitle
                donModifyViewModel?.editTextBoardWriteText?.value = homeModel.homeContent
                donModifyViewModel?.buttonGroupBoardModifyType?.value = homeModel.homeTypeValue
                donModifyViewModel?.editTextBoardWritePointText?.value = homeModel.homePrice.toString()
            }


            // 💥 여기서 Spinner 설정 추가
            val categories = listOf("IT", "디자인", "문서작업", "과외/레슨", "생활서비스", "기타")
            val categoryIndex = categories.indexOf(homeModel.homeCategory)  // homeCategory가 categories 몇 번째인지 찾기

            if (categoryIndex != -1) {
                fragmentDonModifyBinding.spinnerCategory.setSelection(categoryIndex)  // 찾은 인덱스로 선택
            }




            // 이미지도 가져오기,,,
            images.clear()

            // BoardService.gettingImageList를 호출하여 이미지 목록을 가져옴
            val imageUrls = withContext(Dispatchers.IO) {
                HomeService.gettingImageList(boardDocumentId) // Firebase에서 이미지 URL 목록을 가져오는 함수 호출
            }

            // 이미지 URL을 리스트에 추가
            images.addAll(imageUrls.map { it.toString() })

            Log.d("ImageURLs", imageUrls.toString())

            originalImageUrls.addAll(imageUrls.map { it.toString() })

            imageUrls.forEachIndexed { index, downloadUrl ->

                when (index) {
                    0 -> Glide.with(requireContext()).load(downloadUrl)
                        .into(fragmentDonModifyBinding.imageView1BoardWrite)

                    1 -> Glide.with(requireContext()).load(downloadUrl)
                        .into(fragmentDonModifyBinding.imageView2BoardWrite)

                    2 -> Glide.with(requireContext()).load(downloadUrl)
                        .into(fragmentDonModifyBinding.imageView3BoardWrite)
                }
            }

        }
    }


    // 팁 게시글 수정 완료 버튼
    fun modifyDon(){
        fragmentDonModifyBinding.apply {

            var boardImage = mutableListOf<String?>()

            // 대표 사진 이름
            var boardImage2: String? = null

            // boardModel에 새로운 글 내용을 넣어준다.
            homeModel.homeTitle = donModifyViewModel?.editTextBoardWriteTitleText?.value!!
            homeModel.homeContent = donModifyViewModel?.editTextBoardWriteText?.value!!
            homeModel.homePrice = donModifyViewModel?.editTextBoardWritePointText?.value?.toIntOrNull() ?: 0
            homeModel.homeTypeValue = donModifyViewModel?.buttonGroupBoardModifyType?.value!!



            if(homeModel.homeTitle.isEmpty()){
                shopActivity.showMessageDialog("입력 오류", "제목을 입력해주세요", "확인"){
                    shopActivity.showSoftInput(editTextBoardWriteTitle)
                }
                return
            }

            if(homeModel.homeContent.isEmpty()){
                shopActivity.showMessageDialog("입력 오류", "내용을 입력해주세요", "확인"){
                    shopActivity.showSoftInput(editTextBoardWrite)
                }
                return
            }

            if(homeModel.homePrice == 0){
                shopActivity.showMessageDialog("입력 오류", "포인트를 입력해주세요", "확인"){
                    shopActivity.showSoftInput(editTextBoardWritePoint)
                }
                return
            }

            if(images.isEmpty()){
                shopActivity.showMessageDialog("입력 오류", "이미지를 한개 이상 선택해주세요", "확인"){
                }
                return
            }

            progressViewPagerProduct.visibility = View.VISIBLE


            // 카테고리
            val homeCategory = spinnerCategory.selectedItem.toString()

            // 기존 이미지 URL들을 boardImage 리스트에 추가
            boardImage.addAll(homeModel.homeSubImage)

            // 기존 이미지 삭제 반영
            if (deletedImages.isNotEmpty()) {
                deletedImages.forEach { imageUrl ->
                    boardImage.remove(imageUrl)  // 삭제된 이미지를 boardImage에서 제거
                }
            }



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
                            fragmentDonModifyBinding.imageView1BoardWrite.setImageURI(imageUri)
                            shopActivity.saveImageView2(fragmentDonModifyBinding.imageView1BoardWrite)  // 첫 번째 이미지 저장
                        }
                        1 -> {
                            fragmentDonModifyBinding.imageView2BoardWrite.setImageURI(imageUri)
                            shopActivity.saveImageView2(fragmentDonModifyBinding.imageView2BoardWrite)  // 두 번째 이미지 저장
                        }
                        2 -> {
                            fragmentDonModifyBinding.imageView3BoardWrite.setImageURI(imageUri)
                            shopActivity.saveImageView2(fragmentDonModifyBinding.imageView3BoardWrite)  // 세 번째 이미지 저장
                        }
                    }

                    val work = async(Dispatchers.IO) {
                        HomeService.uploadImage("${shopActivity.filePath}/uploadTemp.jpg", fileName)
                    }
                    work.await()

                }

                homeModel.homeSubImage = boardImage

                homeModel.homeMainImage = boardImage2.toString()

                homeModel.homeCategory = homeCategory





                // 글 데이터를 업로드한다.
                val work3 = async(Dispatchers.IO){
                    HomeService.updateBoardData(homeModel)
                }
                work3.join()

                progressViewPagerProduct.visibility = View.GONE

                mainFragment.removeFragment(ShopSubFragmentName.DON_MODIFY_FRAGMENT)
            }
        }
    }

    // 스피터(카테고리 선택) 리스너
    private fun setupCategorySpinner() {
        val spinner = fragmentDonModifyBinding.spinnerCategory

        // 직접 설정한 카테고리 데이터
        val categories = listOf("IT", "디자인", "문서작업", "과외/레슨", "생활서비스", "기타")

        // Spinner 어댑터 설정
        val arrayAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = arrayAdapter

        // 기본 선택 이벤트 처리
        spinner.setSelection(0)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                // 선택된 카테고리를 ViewModel에 저장
                val selectedCategory = categories[position]
                donModifyViewModel.homeCategory.value = selectedCategory
            }

            override fun onNothingSelected(parent: AdapterView<*>) {

                // 아무것도 선택하지 않을 경우 처리
                shopActivity.showMessageDialog("입력 오류", "카테고리를 선택해주세요", "확인"){
                }
            }
        }
    }



    // 이전 화면으로 돌아간다
    fun moveToManagementFragment(){
        mainFragment.removeFragment(ShopSubFragmentName.DON_MODIFY_FRAGMENT)
    }

}