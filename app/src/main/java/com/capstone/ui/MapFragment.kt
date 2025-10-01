package com.capstone.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity.LOCATION_SERVICE
import androidx.core.app.ActivityCompat
import androidx.databinding.DataBindingUtil
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentMapBinding
import com.capstone.firebase.model.HomeModel
import com.capstone.model.UserModel
import com.capstone.util.HomeState
import com.capstone.util.HomeType
import com.capstone.viewmodel.MapViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale


class MapFragment (val mainFragment: MainFragment): Fragment() {

    lateinit var fragmentMapBinding: FragmentMapBinding
    lateinit var shopActivity: ShopActivity


    // 권한 확인을 위한 런처
    lateinit var permissionCheckLauncher: ActivityResultLauncher<Array<String>>

    // 위치 정보 관리 객체
    lateinit var locationManager: LocationManager
    // 위치 측정을 하면 반응하는 리스너
    lateinit var myLocationListener: MyLocationListener
    // 사용자의 현재 위치를 담을 변수
    var userLocation: Location? = null
    // 구글 지도 객체를 담을 변수를 선언한다.
    lateinit var mainGoogleMap: GoogleMap

    // 다이얼로그 열렸나 닫혔나 확인하는 변수
    private var isDialogOpen = false

    // 이미 표시된 마커를 저장할 리스트 (중복 마커 방지용)
    val displayedMarkers = mutableSetOf<String>()

    // 확인할 권한 목록
    val permissionList = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        // 구글 지도에 표시되는 맵 이미지를 최신 버전 이미지로 사용하도록 설정한다.
        MapsInitializer.initialize(requireContext(), MapsInitializer.Renderer.LATEST, null)

        fragmentMapBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_map, container, false)
        fragmentMapBinding.mapViewModel = MapViewModel(this@MapFragment)
        fragmentMapBinding.lifecycleOwner = this@MapFragment

        shopActivity = activity as ShopActivity

        // 구글 지도를 설정하는 함수 호출
        settingGoogleMap()
        // 권한 확인을 위한 런처 생성 메서드 호출
        createPermissionCheckLauncher()
        // 툴바를 구성하는 메서드 호출
        settingToolbar()
        // 픽업지 데이터를 가져오는 메서드
        // gettingPickupLocData()

        // 권한 확인을 위한 런처 가동
        permissionCheckLauncher.launch(permissionList)



        return fragmentMapBinding.root
    }

    // 뒤로 가기
    fun movePrevFragment(){
        mainFragment.removeFragment(ShopSubFragmentName.MAP_FRAGMENT)
    }




    // HomeData와 UserData 가져오기
    fun gettingHomeDataAndSetMarkers() {
        FirebaseFirestore.getInstance()
            .collection("HomeData")
            .get()
            .addOnSuccessListener { homeSnapshot ->
                for (homeDoc in homeSnapshot.documents) {
                    try {
                        val phoneNumber = homeDoc.id
                        val title = homeDoc.getString("homeTitle")
                        val context = homeDoc.getString("homeContent")
                        val homeSeller = homeDoc.getString("homeSeller")

                        if (title != null && context != null && homeSeller != null) {
                            // HomeSeller로 UserData 조회
                            FirebaseFirestore.getInstance()
                                .collection("UserData")
                                .document(homeSeller)
                                .get()
                                .addOnSuccessListener { userDoc ->
                                    val userModel = userDoc.toObject(UserModel::class.java)
                                    val userLoc = userModel?.userLoc

                                    if (userLoc != null) {
                                        // phoneNumber를 기준으로 중복 체크
                                        if (!displayedMarkers.contains(phoneNumber)) {
                                            // 마커 추가
                                            addMarker(userLoc, phoneNumber, title, context)
                                            // 표시된 마커 목록에 phoneNumber 추가
                                            displayedMarkers.add(phoneNumber)
                                        }
                                    }
                                }
                        } else {
                            Log.w("FirebaseWarning", "필수 HomeData 필드 누락 (문서 ID: ${homeDoc.id})")
                        }
                    } catch (e: Exception) {
                        Log.e("FirebaseError", "HomeData 필드 가져오기 오류 (문서 ID: ${homeDoc.id}): ${e.message}")
                    }
                }
            }
    }

    // 마커 추가
    fun addMarker(address: String, phoneNumber: String, title: String, context: String) {
        val geocoder = Geocoder(requireContext(), Locale.getDefault())
        try {
            val addressList = geocoder.getFromLocationName(address, 1)
            if (!addressList.isNullOrEmpty()) {
                val location = addressList[0]
                val centerLat = location.latitude
                val centerLng = location.longitude

                // 랜덤 범위 (예: 1km 내외로 랜덤 위치 생성)
                val randomDistance = 0.01 // 약 1km 범위

                // 위도, 경도에 랜덤 값을 더하여 랜덤 위치 생성
                val randomLat = centerLat + (Math.random() * randomDistance * 2 - randomDistance)  // 위도 범위
                val randomLng = centerLng + (Math.random() * randomDistance * 2 - randomDistance)  // 경도 범위

                // 랜덤 위치로 마커 추가
                val latLng = LatLng(randomLat, randomLng)

                val markerOptions = MarkerOptions()
                    .position(latLng)
                    .title(title)

                val marker = mainGoogleMap.addMarker(markerOptions)
                marker?.tag = MarkerData(phoneNumber, title, context) // tag로 데이터 넘기기

                setupMarkerClickListener(mainGoogleMap)
            } else {
                Log.e("Geocoder", "주소를 찾을 수 없습니다: $address")
            }
        } catch (e: IOException) {
            Log.e("Geocoder", "Geocoder 사용 중 오류 발생", e)
        }
    }


    // 권한 확인을 위해 사용할 런처 생성
    fun createPermissionCheckLauncher() {
        // 런처를 등록한다.
        permissionCheckLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            // 모든 권한에 대해 확인한다.
            permissionList.forEach { permissionName ->
                // 현재 권한이 허용되어 있지 않다면 다이얼로그를 띄운다.
                if (result[permissionName] == false) {
                    // 설정 화면을 띄우는 메서드를 호출한다.
                    startSettingActivity()
                    // 함수 종료
                    return@registerForActivityResult
                }
            }
        }
    }

    // 다시 화면을 업데이트하는 메서드
    override fun onResume() {
        super.onResume()

        // 다이얼로그가 열려 있으면 위치 갱신을 막음
        if (isDialogOpen) {
            return
        }

        // 권한이 승인되었으면 지도와 위치 정보를 다시 갱신
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            // 지도 초기화 및 위치 갱신
            settingGoogleMap()
        } else {
            // 권한이 없으면 권한 요청
            permissionCheckLauncher.launch(permissionList)
        }
    }

    // 애플리케이션의 설정화면을 실행시키는 메서드
    fun startSettingActivity() {
        val materialAlertDialogBuilder = MaterialAlertDialogBuilder(requireContext())
        materialAlertDialogBuilder.setTitle("권한 확인 요청")
        materialAlertDialogBuilder.setMessage("권한을 모두 허용해줘야 정상적은 서비스 이용이 가능합니다")
        materialAlertDialogBuilder.setPositiveButton("설정 화면으로 가기") { _, _ ->
            // 앱 설정 화면으로 이동
            val uri = Uri.fromParts("package", requireContext().packageName, null)
            val permissionIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri)
            permissionIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(permissionIntent)
        }

        // 다이얼로그 띄우고, 앱이 종료되지 않도록
        materialAlertDialogBuilder.setCancelable(false)
        materialAlertDialogBuilder.show()
    }


    // 지도에 현재 위치를 표시하는 메서드
    fun setMyLocation(location: Location) {
        // 사용자의 현재 위치를 변수에 담아준다.
        userLocation = location
        // 현재 위치 측정을 중단한다.
        locationManager.removeUpdates(myLocationListener)

        // 위도와 경도를 관리하는 객체를 생성한다.
        val loc1 = LatLng(location.latitude, location.longitude)

        // 지도를 업데이트할 수 있는 객체를 생성한다.
        val cameraUpdate = CameraUpdateFactory.newLatLngZoom(loc1, 15.0f)
        mainGoogleMap.animateCamera(cameraUpdate)
    }

    // 현재 위치를 측정하는 메서드
    fun getMyLocation() {
        // 권한 허용 여부 확인
        val check1 = ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
        val check2 = ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION)

        // 권한이 없다면 권한 요청
        if (check1 == PackageManager.PERMISSION_DENIED || check2 == PackageManager.PERMISSION_DENIED) {
            permissionCheckLauncher.launch(permissionList)
            return
        }

        // GPS 프로바이더 사용이 가능하다면
        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0.0f, myLocationListener)
        }
        // Network 프로바이더 사용이 가능하다면
        if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0.0f, myLocationListener)
        }
    }

    fun settingGoogleMap() {
        val mapFragment = childFragmentManager.findFragmentById(R.id.map1Fragment) as SupportMapFragment
        mapFragment.getMapAsync {
            mainGoogleMap = it
            mainGoogleMap.uiSettings.isZoomControlsEnabled = true
            mainGoogleMap.mapType = GoogleMap.MAP_TYPE_NORMAL

            locationManager = requireContext().getSystemService(LOCATION_SERVICE) as LocationManager
            myLocationListener = MyLocationListener()

            val check1 = ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            val check2 = ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION)

            if (check1 == PackageManager.PERMISSION_DENIED || check2 == PackageManager.PERMISSION_DENIED) {
                permissionCheckLauncher.launch(permissionList)
                return@getMapAsync
            }

            val gpsSavedLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val networkSavedLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            val passiveSavedLocation = locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)

            if (gpsSavedLocation != null) {
                setMyLocation(gpsSavedLocation)
            } else if (networkSavedLocation != null) {
                setMyLocation(networkSavedLocation)
            } else if (passiveSavedLocation != null) {
                setMyLocation(passiveSavedLocation)
            }

            gettingHomeDataAndSetMarkers() // << 여기!!
        }
    }




    // 위치 측정에 성공하면 동작하는 리스너
    inner class MyLocationListener : LocationListener {
        override fun onLocationChanged(location: Location) {
            Log.d("test100", "위도 : ${location.latitude}, 경도 : ${location.longitude}")
            setMyLocation(location)
        }
    }


    // 툴바를 구성하는 메서드
    fun settingToolbar() {
        fragmentMapBinding.toolbarGoogleMap.inflateMenu(R.menu.menu_pickup_google_map_toolbar)
        fragmentMapBinding.toolbarGoogleMap.setOnMenuItemClickListener {
            when(it.itemId){
                R.id.btnGetMyLocation ->{
                    // 내 위치로
                    getMyLocation()
                }
            }
            true
        }
    }

    // 마커 클릭 리스너
    fun setupMarkerClickListener(mainGoogleMap: GoogleMap) {
        mainGoogleMap.setOnMarkerClickListener { marker ->
            val markerData = marker.tag as? MarkerData
            markerData?.let {
                showCustomDialog(it.phoneNumber, it.title, it.context)
            }
            true
        }
    }

    // 다이얼로그 띄우는 메서드
    fun showCustomDialog(phoneNumber: String, title: String, context: String) {
//        if (isDialogOpen) return
//        isDialogOpen = true

        val dialog = ConfirmDialogFragment(title, context, phoneNumber, mainFragment)
                    dialog.isCancelable = false
                    activity?.let { dialog.show(it.supportFragmentManager, "ConfirmDialog") }
                }
    }

    // 마커에 저장할 데이터
    data class MarkerData(val phoneNumber: String, val title: String, val context: String)


