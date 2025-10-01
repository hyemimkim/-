package com.capstone.activity

import android.content.DialogInterface
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.commit
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.capstone.R
import com.capstone.databinding.ActivityShopBinding
import com.capstone.ui.MainFragment
import com.google.android.material.transition.MaterialSharedAxis
import kotlin.concurrent.thread
import com.capstone.viewmodel.ShopViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class ShopActivity : AppCompatActivity() {

    lateinit var activityShopBinding: ActivityShopBinding

    // 현재 Fragment와 다음 Fragment를 담을 변수
    var newFragment: Fragment? = null
    var oldFragment: Fragment? = null

    // 카메라나 앨범을 사용하는 Fragment를 받을 변수
    var pictureFragment:Fragment? = null
    // 촬영된 사진이 위치할 경로
    lateinit var filePath:String
    // 저장된 파일에 접근하기 위한 Uri
    lateinit var contentUri:Uri
    // 사진 촬영을 위한 런처
    lateinit var cameraLauncher: ActivityResultLauncher<Intent>
    // 앨범을 위한 런처
    lateinit var albumLauncher: ActivityResultLauncher<PickVisualMediaRequest>


    // 로그인한 사용자의 문서 id와 이름을 받을 변수
    var userDocumentID = ""
    var userName = ""
    var userId = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // enableEdgeToEdge()
        activityShopBinding =
            DataBindingUtil.setContentView(this@ShopActivity, R.layout.activity_shop)
        activityShopBinding.lifecycleOwner = this@ShopActivity
        val shopViewModel = ViewModelProvider(this)[ShopViewModel::class.java]
        activityShopBinding.shopViewModel = shopViewModel

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 외부 저장소 경로를 가져온다.
        filePath = getExternalFilesDir(null).toString()

        // 사용자 문서 id와 닉네임을 받는다.
        userDocumentID = intent.getStringExtra("user_document_id")!!
        userName = intent.getStringExtra("user_name")!!
        userId = intent.getStringExtra("user_id")!!

        replaceFragment(ShopFragmentName.MAIN_FRAGMENT, false, false, null)
    }


    fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }



    // 이미지 뷰에 있는 이미지를 파일로 저장한다.
    fun saveImageView(imageView:ImageView){
        // ImageView에서 이미지 데이터를 추출한다.
        val bitmapDrawable = imageView.drawable as BitmapDrawable
        val bitmap = bitmapDrawable.bitmap

        // 저장할 파일의 경로
        val file = File("${filePath}/uploadTemp.jpg")
        // 파일로 저장한다.
        val fileOutputStream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream)
        fileOutputStream.flush()
        fileOutputStream.close()
    }




    fun saveImageView2(imageView: ImageView) {
        // ImageView에서 drawable 객체를 가져온다.
        val drawable = imageView.drawable

        // drawable이 BitmapDrawable인지 확인
        if (drawable is BitmapDrawable) {
            val bitmap = drawable.bitmap

            // 저장할 파일의 경로
            val file = File("${filePath}/uploadTemp.jpg")
            try {
                // 파일로 저장한다.
                val fileOutputStream = FileOutputStream(file)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream)
                fileOutputStream.flush()
                fileOutputStream.close()
            } catch (e: IOException) {
                e.printStackTrace()  // 예외를 출력하거나 적절한 예외 처리를 추가
            }
        } else {
            // BitmapDrawable이 아닐 경우 처리
            Log.e("saveImageView", "Drawable is not a BitmapDrawable or is null")
        }
    }




    // 프래그먼트를 교체하는 함수
    fun replaceFragment(
        fragmentName: ShopFragmentName,
        isAddToBackStack: Boolean,
        animate: Boolean,
        dataBundle: Bundle?
    ) {
        // newFragment가 null이 아니라면 oldFragment 변수에 담아준다.
        if (newFragment != null) {
            oldFragment = newFragment
        }

        // 프래그먼트 객체
        newFragment = when (fragmentName) {
            // 메인 화면 (상품 목록 화면)
            ShopFragmentName.MAIN_FRAGMENT -> MainFragment()
        }

        // bundle 객체가 null이 아니라면
        if (dataBundle != null) {
            newFragment?.arguments = dataBundle
        }

        // 프래그먼트 교체
        supportFragmentManager.commit {

            if (animate) {
                // 만약 이전 프래그먼트가 있다면
                if (oldFragment != null) {
                    oldFragment?.exitTransition =
                        MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ true)
                    oldFragment?.reenterTransition =
                        MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ false)
                }

                newFragment?.exitTransition =
                    MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ true)
                newFragment?.reenterTransition =
                    MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ false)
                newFragment?.enterTransition =
                    MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ true)
                newFragment?.returnTransition =
                    MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ false)
            }

            replace(R.id.fragmentContainerShop, newFragment!!)
            if (isAddToBackStack) {
                addToBackStack(fragmentName.str)
            }
        }
    }

    // 프래그먼트를 BackStack에서 제거하는 메서드
    fun removeFragment(fragmentName: ShopFragmentName) {
        supportFragmentManager.popBackStack(
            fragmentName.str,
            FragmentManager.POP_BACK_STACK_INCLUSIVE
        )
    }

    // 키보드 올리는 메서드
    fun showSoftInput(view: View){
        view.post{
            // 입력을 관리하는 매니저
            val inputManager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            // 포커스를 준다.
            view.requestFocus()

            thread {
                SystemClock.sleep(500)
                // 키보드를 올린다.
                inputManager.showSoftInput(view, 0)
            }
        }
    }

    // 서버에 있는 이미지를 가져와 ImageView에 보여준다.
    fun showServiceImage(imageUri: Uri, imageView: ImageView){
        Glide.with(this@ShopActivity).load(imageUri).into(imageView)
    }

    // 키보드를 내리는 메서드
    fun hideSoftInput(){
        // 포커스가 있는 뷰가 있다면
        if(currentFocus != null){
            // 입력을 관리하는 매니저
            val inputManager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            // 키보드를 내린다.
            inputManager.hideSoftInputFromWindow(currentFocus?.windowToken, 0)
            // 포커스를 해제한다.
            currentFocus?.clearFocus()
        }
    }

    // 다이얼로그를 통해 메시지를 보여주는 함수
    fun showMessageDialog(title:String, message:String, posTitle:String, callback:()-> Unit){
        val builder = MaterialAlertDialogBuilder(this@ShopActivity)
        builder.setTitle(title)
        builder.setMessage(message)
        builder.setPositiveButton(posTitle){ dialogInterface: DialogInterface, i: Int ->
            callback()
        }
        builder.show()
    }

}

// 프래그먼트들을 나타내는 값들
enum class ShopFragmentName(var number: Int, var str: String) {
    MAIN_FRAGMENT(1,"MainFragment"),
}