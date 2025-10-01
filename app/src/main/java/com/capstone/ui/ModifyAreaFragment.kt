package com.capstone.ui

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentModifyAreaBinding
import com.capstone.databinding.FragmentTipReadBinding
import com.capstone.firebase.model.HomeModel
import com.capstone.firebase.service.HomeService
import com.capstone.firebase.service.UserService
import com.capstone.model.UserModel
import com.capstone.viewmodel.ModifyAreaViewModel
import com.capstone.viewmodel.TipReadViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class ModifyAreaFragment (val mainFragment: MainFragment) : Fragment() {

    lateinit var fragmentModifyAreaBinding: FragmentModifyAreaBinding
    lateinit var shopActivity: ShopActivity

    private lateinit var regionRecyclerView: RecyclerView
    private lateinit var regionAdapter: ArrayAdapter<String>
    private lateinit var subRegionAdapter: SubRegionAdapter

    private val regions = arrayOf(
        "서울특별시", "부산광역시", "대구광역시", "인천광역시", "광주광역시",
        "대전광역시", "울산광역시", "세종특별자치시", "경기도", "강원도",
        "충청북도", "충청남도", "경상북도", "경상남도", "전라북도",
        "전라남도", "제주특별자치도"
    )

    private val subRegionsMap = mapOf(
        "서울특별시" to arrayOf(
            "강남구", "강동구", "강북구", "강서구", "관악구", "광진구", "구로구", "금천구", "노원구", "도봉구", "동대문구", "동작구",
            "마포구", "서대문구", "서초구", "성동구", "성북구", "송파구", "양천구", "영등포구", "용산구", "은평구", "종로구", "중구",
            "중랑구"
        ),
        "부산광역시" to arrayOf(
            "강서구", "금정구", "기장군", "남구", "동구", "동래구", "부산진구", "북구", "사상구", "사하구", "서구", "수영구",
            "연제구", "영도구", "중구", "해운대구"
        ),
        "인천광역시" to arrayOf(
            "강화군", "계양구", "미추홀구", "남동구", "동구", "부평구", "서구", "연수구", "옹진군", "중구"
        ),
        "대구광역시" to arrayOf(
            "중구", "동구", "서구", "남구", "북구", "수성구", "달서구", "달성군", "군위군"
        ),
        "광주광역시" to arrayOf(
            "동구", "서구", "남구", "북구", "광산구"
        ),
        "대전광역시" to arrayOf(
            "대덕구", "동구", "서구", "유성구", "중구"
        ),
        "울산광역시" to arrayOf(
            "남구", "동구", "북구", "울주군", "중구"
        ),
        "세종특별자치시" to arrayOf("."),
        "경기도" to arrayOf(
            "가평군", "고양시", "과천시", "광명시", "광주시", "구리시", "군포시", "김포시", "남양주시", "동두천시", "부천시",
            "성남시", "수원시", "시흥시", "안산시", "안성시", "안양시", "양주시", "양평군", "여주시", "연천군", "오산시",
            "용인시", "의왕시", "의정부시", "이천시", "파주시", "평택시", "포천시", "하남시", "화성시"
        ),
        "강원도" to arrayOf(
            "강릉시", "고성군", "동해시", "삼척시", "속초시", "양구군", "양양군", "영월군", "원주시", "인제군", "정선군",
            "철원군", "춘천시", "태백시", "평창군", "홍천군", "화천군", "횡성군"
        ),
        "충청북도" to arrayOf(
            "괴산군", "단양군", "보은군", "영동군", "옥천군", "음성군", "제천시", "증평군", "진천군", "청주시", "충주시"
        ),
        "충청남도" to arrayOf(
            "계룡시", "공주시", "금산군", "논산시", "당진시", "보령시", "부여군", "서산시", "서천군", "아산시", "예산군",
            "천안시", "청양군", "태안군", "홍성군"
        ),
        "경상북도" to arrayOf(
            "경산시", "경주시", "고령군", "구미시", "김천시", "문경시", "봉화군", "상주시", "성주군", "안동시", "영덕군",
            "영양군", "영주시", "영천시", "예천군", "울릉군", "울진군", "의성군", "청도군", "청송군", "칠곡군", "포항시"
        ),
        "경상남도" to arrayOf(
            "거제시", "거창군", "고성군", "김해시", "남해군", "밀양시", "사천시", "산청군", "양산시", "의령군", "진주시",
            "창녕군", "창원시", "통영시", "하동군", "함안군", "함양군", "합천군"
        ),
        "전라북도" to arrayOf(
            "고창군", "군산시", "김제시", "남원시", "무주군", "부안군", "순창군", "완주군", "익산시", "임실군", "장수군",
            "전주시", "정읍시", "진안군"
        ),
        "전라남도" to arrayOf(
            "강진군", "고흥군", "곡성군", "광양시", "구례군", "나주시", "담양군", "목포시", "무안군", "보성군", "순천시",
            "신안군", "여수시", "영광군", "영암군", "완도군", "장성군", "장흥군", "진도군", "함평군", "해남군", "화순군"
        ),
        "제주특별자치도" to arrayOf("서귀포시", "제주시")
    )

    // 선택된 지역과 하위 지역을 저장할 변수
    private var selectedRegion: String? = null
    private var selectedSubRegion: String? = null

    private var selectedArea: String = "" // 결합된 지역을 저장할 변수


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        fragmentModifyAreaBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_modify_area, container, false)
        fragmentModifyAreaBinding.modifyAreaViewModel = ModifyAreaViewModel(this@ModifyAreaFragment)
        fragmentModifyAreaBinding.lifecycleOwner = this@ModifyAreaFragment

        shopActivity = activity as ShopActivity



        // 첫 번째 화면의 지역 선택용 ChipGroup 설정
        val regionChipGroup = fragmentModifyAreaBinding.root.findViewById<ChipGroup>(R.id.regionChipGroup)
        regions.forEach { region ->
            val chip = Chip(context).apply {
                text = region
                isCheckable = true
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedRegion = region
                        updateSubRegions(region) // 지역이 선택되면 하위 지역을 업데이트
                    }else {
                        selectedRegion = null  // 선택 해제 시 null 처리
                        updateSubRegions("")  // 하위 지역 초기화
                    }
                }
            }
            regionChipGroup.addView(chip)
        }

        // RecyclerView에 하위 지역 어댑터 설정
        subRegionAdapter = SubRegionAdapter()
        regionRecyclerView = fragmentModifyAreaBinding.root.findViewById(R.id.subRegionRecyclerView)
        regionRecyclerView.layoutManager = LinearLayoutManager(context)
        regionRecyclerView.adapter = subRegionAdapter


        return fragmentModifyAreaBinding.root
    }

    // 선택된 지역에 맞는 하위 지역 업데이트
    private fun updateSubRegions(selectedRegion: String) {
        val subRegions = subRegionsMap[selectedRegion] ?: emptyArray()
        subRegionAdapter.submitList(subRegions.toList())

        // 하위 지역을 선택할 때, 선택된 하위 지역을 저장
        subRegionAdapter.setOnSubRegionSelectedListener { selectedSubRegion ->
            this.selectedSubRegion = selectedSubRegion  // 하위 지역 저장


            // 결합된 지역을 업데이트
            fragmentModifyAreaBinding.modifyAreaViewModel?.combinedRegionTextView?.value  = "${selectedRegion} ${selectedSubRegion}"
            // 로그로 결합된 지역 값 확인
            Log.d("RegionSelection", "Selected Region: $selectedRegion, Selected SubRegion: $selectedSubRegion")

        }
    }


    // 선택 완료
    fun areaDone(){

        selectedArea = fragmentModifyAreaBinding.modifyAreaViewModel?.combinedRegionTextView?.value!!

        val userDocumentID = shopActivity.userDocumentID

        // 업로드
        CoroutineScope(Dispatchers.Main).launch {


            // 서버에 저장할 글 데이터
            val userModel = UserModel()
            userModel.userDocumentID = userDocumentID
            userModel.userLoc = selectedArea

            // 저장한다.
            val work2 = async(Dispatchers.IO){
                UserService.addBoardData(userModel)
            }
            work2.await()

            mainFragment.removeFragment(ShopSubFragmentName.MODIFY_AREA_FRAGMENT)
        }


    }

    // 이전 화면으로 이동
    fun moveToManagementFragment(){
        mainFragment.removeFragment(ShopSubFragmentName.MODIFY_AREA_FRAGMENT)
    }

}