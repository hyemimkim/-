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
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.databinding.DataBindingUtil
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentDonWriteBinding
import com.capstone.databinding.FragmentHomeBinding
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.model.HomeModel
import com.capstone.firebase.service.BoardService
import com.capstone.firebase.service.HomeService
import com.capstone.ui.TipWriteFragment.Companion
import com.capstone.viewmodel.DonWriteViewModel
import com.capstone.viewmodel.HomeViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class DonWriteFragment(val mainFragment:MainFragment) : Fragment() {

    lateinit var fragmentDonWriteBinding: FragmentDonWriteBinding
    lateinit var shopActivity: ShopActivity

    // ViewModel 초기화
    private val donWriteViewModel: DonWriteViewModel by lazy {
        DonWriteViewModel(this@DonWriteFragment)
    }


    // 이미지 URL을 저장할 리스트
    var images = mutableListOf<String?>()

    var categoryName: String? = null

    // 갤러리, 카메라 선택
    companion object {
        const val REQUEST_IMAGE_PICK = 1
        const val REQUEST_CAMERA_CAPTURE = 2
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        fragmentDonWriteBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_don_write, container, false)
        fragmentDonWriteBinding.donWriteViewModel = DonWriteViewModel(this@DonWriteFragment)
        fragmentDonWriteBinding.lifecycleOwner = this@DonWriteFragment

        shopActivity = activity as ShopActivity

        categoryName = arguments?.getString("categoryName")

        // Spinner 초기화
        setupCategorySpinner()

        // 카메라나 앨범에서 이미지를 가져왔는지 체크
        fragmentDonWriteBinding.imageButtonBoardWrite.setOnClickListener {
            showImagePickerDialog()
        }


        // 이미지 삭제 이벤트 핸들러
        fragmentDonWriteBinding.imageView1BoardWriteDelete.setOnClickListener {
            // 이미지뷰 초기화
            //fragmentDonWriteBinding.imageView1BoardWrite.setImageDrawable(null)

            // 이미지 URL 목록에서 제거
            if (images.size >= 1) {
                images.removeAt(0)
                updateImageViews()
            }
        }

        fragmentDonWriteBinding.imageView2BoardWriteDelete.setOnClickListener {
           // fragmentDonWriteBinding.imageView2BoardWrite.setImageDrawable(null)
            if (images.size >= 2) {
                images.removeAt(1)
                updateImageViews()
            }
        }

        fragmentDonWriteBinding.imageView3BoardWriteDelete.setOnClickListener {
            // fragmentDonWriteBinding.imageView3BoardWrite.setImageDrawable(null)
            if (images.size >= 3) {
                images.removeAt(2)
                updateImageViews()
            }
        }

        return fragmentDonWriteBinding.root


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
        startActivityForResult(intent, DonWriteFragment.REQUEST_IMAGE_PICK)
    }

    // 카메라 열기
    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, DonWriteFragment.REQUEST_CAMERA_CAPTURE)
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
        fragmentDonWriteBinding.imageView1BoardWrite.setImageDrawable(null)
        fragmentDonWriteBinding.imageView2BoardWrite.setImageDrawable(null)
        fragmentDonWriteBinding.imageView3BoardWrite.setImageDrawable(null)

        // 이미지 리스트에 따라 다시 설정
        if (images.size >= 1) {
            fragmentDonWriteBinding.imageView1BoardWrite.setImageURI(Uri.parse(images[0]))
        }
        if (images.size >= 2) {
            fragmentDonWriteBinding.imageView2BoardWrite.setImageURI(Uri.parse(images[1]))
        }
        if (images.size >= 3) {
            fragmentDonWriteBinding.imageView3BoardWrite.setImageURI(Uri.parse(images[2]))
        }
    }


//    // 선택된 이미지뷰에 이미지를 표시
//    private fun updateImageViews() {
//        when (images.size) {
//            1 -> fragmentDonWriteBinding.imageView1BoardWrite.setImageURI(Uri.parse(images[0]))
//            2 -> fragmentDonWriteBinding.imageView2BoardWrite.setImageURI(Uri.parse(images[1]))
//            3 -> fragmentDonWriteBinding.imageView3BoardWrite.setImageURI(Uri.parse(images[2]))
//        }
//    }

    // 카메라나 갤러리에서 결과를 받기 위한 콜백 메서드
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && data != null) {
            when (requestCode) {
                DonWriteFragment.REQUEST_IMAGE_PICK -> {
                    val imageUri: Uri = data.data!!
                    displayImage(imageUri)
                }
                DonWriteFragment.REQUEST_CAMERA_CAPTURE -> {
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

    // 등록하기 버튼
    fun registerDon(){
        fragmentDonWriteBinding.apply {

            // 게시글 제목
            val homeTitle = donWriteViewModel?.editTextBoardWriteTitleText?.value!!
            // 작성자 구분값
            val homeSeller = shopActivity.userDocumentID
            // 게시글 내용
            val homeContent = donWriteViewModel?.editTextBoardWriteText?.value!!
            // 첨부 사진 파일 이름
            val boardImage = mutableListOf<String?>()
            // 대표 사진 이름
            var boardImage2: String? = null
            // 작성자 닉네임
            var homeName1 = shopActivity.userName

            // 시간
            val homeTimeStamp = System.currentTimeMillis()
            // 포인트
            val homePrice = donWriteViewModel?.editTextBoardWritePointText?.value!!
            // 카테고리
            val homeCategory = spinnerCategory.selectedItem.toString()

            // 온/오프 구분값
            var homeTypeValue = donWriteViewModel?.buttonGroupBoardModifyType?.value!!

            if(homeTitle.isEmpty()){
                shopActivity.showMessageDialog("입력 오류", "제목을 입력해주세요", "확인"){
                    shopActivity.showSoftInput(editTextBoardWriteTitle)
                }
                return
            }

            if(homePrice.isEmpty()){
                shopActivity.showMessageDialog("입력 오류", "포인트를 입력해주세요", "확인"){
                    shopActivity.showSoftInput(editTextBoardWritePoint)
                }
                return
            }

            if(homeContent.isEmpty()){
                shopActivity.showMessageDialog("입력 오류", "내용을 입력해주세요", "확인"){
                    shopActivity.showSoftInput(editTextBoardWrite)
                }
                return
            }

            if(images.isEmpty()){
                shopActivity.showMessageDialog("입력 오류", "이미지를 한개 이상 선택해주세요", "확인"){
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
                            fragmentDonWriteBinding.imageView1BoardWrite.setImageURI(imageUri)
                            shopActivity.saveImageView(fragmentDonWriteBinding.imageView1BoardWrite)  // 첫 번째 이미지 저장
                        }
                        1 -> {
                            fragmentDonWriteBinding.imageView2BoardWrite.setImageURI(imageUri)
                            shopActivity.saveImageView(fragmentDonWriteBinding.imageView2BoardWrite)  // 두 번째 이미지 저장
                        }
                        2 -> {
                            fragmentDonWriteBinding.imageView3BoardWrite.setImageURI(imageUri)
                            shopActivity.saveImageView(fragmentDonWriteBinding.imageView3BoardWrite)  // 세 번째 이미지 저장
                        }
                    }

                    val work = async(Dispatchers.IO) {
                        HomeService.uploadImage("${shopActivity.filePath}/uploadTemp.jpg", fileName)
                    }
                    work.await()
                }

                // 서버에 저장할 글 데이터
                val homeModel = HomeModel()
                homeModel.homeTitle = homeTitle
                homeModel.homeContent = homeContent
                homeModel.homePrice = homePrice.toInt()
                homeModel.homeSubImage = boardImage
                homeModel.homeTimeStamp = homeTimeStamp
                homeModel.homeCategory = homeCategory
                homeModel.homeTypeValue = homeTypeValue
                homeModel.homeSeller = homeSeller
                homeModel.homeMainImage = boardImage2.toString()
                homeModel.homeName  = homeName1

                // 저장한다.
                val work2 = async(Dispatchers.IO){
                    HomeService.addBoardData(homeModel)
                }
                val documentId = work2.await()


                progressViewPagerProduct.visibility = View.VISIBLE

                // 문서의 아이디를 전달한다.
                val dataBundle = Bundle()
                dataBundle.putString("homeDocumentId", documentId)
                mainFragment.replaceFragment(ShopSubFragmentName.DON_READ_FRAGMENT, true, true, dataBundle)
            }
        }

    }

    // 뒤로가기 버튼
    fun moveToManagementFragment() {
        mainFragment.removeFragment(ShopSubFragmentName.DON_WRITE_FRAGMENT)
    }

    // 스피터(카테고리 선택) 리스너
    private fun setupCategorySpinner() {
        val spinner = fragmentDonWriteBinding.spinnerCategory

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
                donWriteViewModel.homeCategory.value = selectedCategory
            }

            override fun onNothingSelected(parent: AdapterView<*>) {

                // 아무것도 선택하지 않을 경우 처리
                shopActivity.showMessageDialog("입력 오류", "카테고리를 선택해주세요", "확인"){
                }
            }
        }
    }

}