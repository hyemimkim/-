package com.capstone.ui

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.View.OnLongClickListener
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.capstone.R
import com.capstone.activity.ShopActivity
import com.capstone.databinding.FragmentChatBinding
import com.capstone.databinding.ItemChattingListRowBinding
import com.capstone.util.ChatViewModelFactory
import com.capstone.viewmodel.ChatViewModel
import com.capstone.viewmodel.ChattingViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder


class ChatFragment(val mainFragment: MainFragment) : Fragment() {

    private lateinit var fragmentChatBinding: FragmentChatBinding
    private lateinit var chattingListViewModel: ChatViewModel
    private lateinit var shopActivity: ShopActivity


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        fragmentChatBinding = FragmentChatBinding.inflate(inflater, container, false)
        shopActivity = activity as ShopActivity

        // chattingListViewModel = ViewModelProvider(this)[ChatViewModel::class.java]

        // 데이터 바인딩을 설정
//        fragmentChatBinding.chattingListViewModel = chattingListViewModel
//        fragmentChatBinding.lifecycleOwner = viewLifecycleOwner

        val factory = ChatViewModelFactory(shopActivity)
        chattingListViewModel = ViewModelProvider(this, factory).get(ChatViewModel::class.java)

        initData()
        initUI()
        observe()

        chattingListViewModel.getChattingList()

        return fragmentChatBinding.root
    }

    private fun initData() {
        chattingListViewModel.run {
            getChattingList()
        }
    }

    private fun initUI() {
        fragmentChatBinding.run {
            toolbarChattingList.run {
                setTitle("채팅 목록")
                inflateMenu(R.menu.menu_chat)

                setOnMenuItemClickListener {
                    when (it.itemId) {
                        R.id.menu_item_chatting -> {
                            val dialogView =
                                layoutInflater.inflate(R.layout.dialog_enter_nickname, null)
                            val editTextNickname =
                                dialogView.findViewById<TextView>(R.id.editTextNickname)

                            MaterialAlertDialogBuilder(shopActivity)
                                .setTitle("닉네임으로 채팅하기")
                                .setView(dialogView)
                                .setPositiveButton("확인") { dialog, _ ->
                                    val nickname = editTextNickname.text.toString().trim()
                                    if (nickname.isEmpty()) {
                                        shopActivity.showToast("닉네임을 입력해주세요.")
                                        return@setPositiveButton
                                    }

                                    // Firebase에서 닉네임으로 사용자 검색
                                    val db =
                                        com.google.firebase.firestore.FirebaseFirestore.getInstance()

                                    // 자기 자신 닉네임 입력 방지
                                    if (nickname == shopActivity.userName) {
                                        shopActivity.showToast("본인에게는 보낼 수 없습니다.")
                                        return@setPositiveButton
                                    }

                                    // 기존 채팅방 확인
                                    db.collection("chattingRooms")
                                        .whereEqualTo("chattingRoomUserId", shopActivity.userId)
                                        .whereEqualTo("chattingRoomUserIdCounterpart", nickname)
                                        .get()
                                        .addOnSuccessListener { documents ->
                                            if (!documents.isEmpty) {
                                                // 기존 채팅방이 있으면 그 채팅방으로 이동
                                                val doc = documents.first()
                                                val existingChatRoomId = doc.id

                                                // 채팅방 이동
                                                val bundle = Bundle()
                                                bundle.putString(
                                                    "chattingRoomId",
                                                    existingChatRoomId
                                                )
                                                mainFragment.replaceFragment(
                                                    ShopSubFragmentName.CHATTING_FRAGMENT,
                                                    true,
                                                    true,
                                                    bundle
                                                )
                                            } else {
                                                // 기존 채팅방이 없으면 새로운 채팅방 생성
                                                db.collection("UserData")
                                                    .whereEqualTo("userName", nickname)
                                                    .get()
                                                    .addOnSuccessListener { userDocuments ->
                                                        if (userDocuments.isEmpty) {
                                                            shopActivity.showToast("존재하지 않는 사용자입니다.")
                                                        } else {
                                                            val doc = userDocuments.first()
                                                            val targetUserId =
                                                                doc.getString("userId")
                                                                    ?: return@addOnSuccessListener

                                                            // 채팅방 ID 만들어
                                                            val chatRoomId =
                                                                generateRandomChatRoomId()

                                                            // 채팅방 문서 생성
                                                            val chatRoomData = hashMapOf(
                                                                "chattingRoomBlock" to false,
                                                                "chattingRoomUserId" to shopActivity.userId,
                                                                "chattingRoomUserIdCounterpart" to targetUserId,
                                                                // "chattingRoomMessages" to listOf<String?>()
                                                            )

                                                            db.collection("chattingRooms")
                                                                .document(chatRoomId)
                                                                .set(chatRoomData)
                                                                .addOnSuccessListener {
                                                                    Toast.makeText(
                                                                        shopActivity,
                                                                        "채팅방이 생성되었습니다.",
                                                                        Toast.LENGTH_SHORT
                                                                    ).show()

                                                                    // 채팅방 이동
                                                                    val bundle = Bundle()
                                                                    bundle.putString(
                                                                        "chattingRoomUserIdCounterpart",
                                                                        targetUserId
                                                                    )
                                                                    mainFragment.replaceFragment(
                                                                        ShopSubFragmentName.CHATTING_FRAGMENT,
                                                                        true,
                                                                        true,
                                                                        bundle
                                                                    )
                                                                }
                                                        }
                                                    }
                                                    .addOnFailureListener {
                                                        shopActivity.showToast("네트워크 오류가 발생했습니다.")
                                                    }
                                            }
                                        }
                                        .addOnFailureListener {
                                            shopActivity.showToast("네트워크 오류가 발생했습니다.")
                                        }

                                    dialog.dismiss()
                                }
                                .setNegativeButton("닫기") { dialog, _ -> dialog.dismiss() }
                                .show()

                            true
                        }
                    }
                    false
                }
            }

            recyclerViewChattingList.run {
                adapter = RecyclerAdapter()
                layoutManager = LinearLayoutManager(shopActivity)
                chattingListViewModel?.getChattingList()
                chattingListViewModel?.notifyNewMessage()
            }
        }
    }


    private fun observe() {
        chattingListViewModel.chattingList.observe(viewLifecycleOwner) {
            Log.d("ChatFragment", "chattingList size: ${it.size}")
            chattingListViewModel.getUserList(chattingListViewModel.chattingList)
            fragmentChatBinding.run {
                recyclerViewChattingList.run {
                    adapter?.notifyDataSetChanged()
                }
            }
        }
        chattingListViewModel.chattingRoomUserCounterpartList.observe(viewLifecycleOwner) {
            fragmentChatBinding.run {
                recyclerViewChattingList.run {
                    adapter?.notifyDataSetChanged()
                }
            }
        }
        ChatViewModel.receivingState.observe(viewLifecycleOwner) {
            chattingListViewModel.getChattingList()
        }
    }


    inner class RecyclerAdapter : RecyclerView.Adapter<RecyclerAdapter.ViewHolder>() {
        inner class ViewHolder(itemChattingListRowBinding: ItemChattingListRowBinding) :
            RecyclerView.ViewHolder(itemChattingListRowBinding.root), OnClickListener,
            OnLongClickListener {

            var textViewName: TextView
            var textViewMessage: TextView
            var textViewDate: TextView


            init {
                textViewName = itemChattingListRowBinding.textViewItemChattingListName
                textViewMessage = itemChattingListRowBinding.textViewItemChattingListMessage
                textViewDate = itemChattingListRowBinding.textViewItemChattingListDate
            }

            // 채팅방 이동
            override fun onClick(p0: View?) {
                val bundle = Bundle()
                bundle.putString(
                    "chattingRoomUserIdCounterpart",
                    chattingListViewModel.chattingList.value!![position].chattingRoomUserIdCounterpart
                )
                mainFragment.replaceFragment(
                    ShopSubFragmentName.CHATTING_FRAGMENT,
                    true,
                    true,
                    bundle
                )
            }


            // 채팅방 삭제
            override fun onLongClick(p0: View?): Boolean {
                val dialogBuilder = AlertDialog.Builder(shopActivity)
                dialogBuilder.setTitle("채팅방을 나가시겠습니까?")  // 다이얼로그 제목
                    .setMessage("채팅방을 나가면 해당 채팅방이 목록에서 삭제됩니다.")  // 다이얼로그 메시지
                    .setPositiveButton("나가기") { dialog, which ->
                        // 나가기 버튼 클릭 시 채팅방 나가기 처리
                        chattingListViewModel.leaveChattingRoom(
                            shopActivity.userId,
                            chattingListViewModel.chattingList.value!![position].chattingRoomUserIdCounterpart
                        )
                    }
                    .setNegativeButton("취소") { dialog, which ->
                        // 취소 버튼 클릭 시 다이얼로그 닫기
                        dialog.dismiss()
                    }

                // 다이얼로그 생성 후 표시
                val dialog = dialogBuilder.create()
                dialog.show()

                return true
            }

        }


        // ViewHolder 반환
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val itemChattingListRowBinding = ItemChattingListRowBinding.inflate(layoutInflater)
            val viewHolder = ViewHolder(itemChattingListRowBinding)

            // 클릭 이벤트 설정
            itemChattingListRowBinding.root.setOnClickListener(viewHolder)
            itemChattingListRowBinding.root.setOnLongClickListener(viewHolder)

            // 가로 세로 길이 설정
            val params = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            )
            itemChattingListRowBinding.root.layoutParams = params

            return viewHolder
        }

        // 전체 행 개수 반환
        override fun getItemCount(): Int {
            return chattingListViewModel.chattingList.value!!.size
        }


//        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//            // 메시지가 존재하는지 확인
//            val messages = chattingListViewModel.chattingList.value!![position].chattingRoomMessages
//            val lastMessage = messages.lastOrNull()
//
//            // 메시지가 있으면 표시하고, 없으면 기본값 표시
//            if (lastMessage != null) {
//                holder.textViewName.text = chattingListViewModel.chattingRoomUserCounterpartList.value!![position].userName
//                holder.textViewMessage.text = lastMessage.messageContent
//                holder.textViewDate.text = lastMessage.messageDate
//            } else {
//                holder.textViewMessage.text = "메시지가 없습니다."
//                holder.textViewDate.text = "없음"
//            }
//        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            // 채팅 리스트와 사용자 리스트가 null이 아니고 크기가 0 이상인지 확인
            val chattingList = chattingListViewModel.chattingList.value
            val chattingRoomUserCounterpartList = chattingListViewModel.chattingRoomUserCounterpartList.value

            // 리스트가 null이 아니고, position이 리스트의 크기보다 작은지 확인
            if (chattingList != null && chattingRoomUserCounterpartList != null &&
                position < chattingList.size && position < chattingRoomUserCounterpartList.size) {

                val messages = chattingList[position].chattingRoomMessages
                val lastMessage = messages.lastOrNull()

                // 메시지가 있으면 표시하고, 없으면 기본값 표시
                if (lastMessage != null) {
                    holder.textViewName.text = chattingRoomUserCounterpartList[position].userName
                    holder.textViewMessage.text = lastMessage.messageContent
                    holder.textViewDate.text = lastMessage.messageDate
                } else {
                    holder.textViewMessage.text = "메시지가 없습니다."
                    holder.textViewDate.text = "없음"
                }
            } else {
                // 리스트가 비어있거나 인덱스가 잘못되었을 경우 기본값 표시
                holder.textViewName.text = "알 수 없는 사용자"
                holder.textViewMessage.text = "메시지가 없습니다."
                holder.textViewDate.text = "없음"
            }
        }



    }

    // 임의의 길이 (예: 16글자)
    fun generateRandomChatRoomId(length: Int = 16): String {
        val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..length)
            .map { chars.random() }
            .joinToString("")
    }


}