package com.capstone.firebase.service

import android.net.Uri
import com.capstone.firebase.model.BoardModel
import com.capstone.firebase.repository.BoardRepository
import com.capstone.firebase.repository.UserRepository
import com.capstone.firebase.vo.BoardVO
import com.capstone.firebase.vo.UserVO

class BoardService {
    companion object{

        // 글 id받아서 이미지리스트 받아오기
        suspend fun gettingImageList(productDocumentId: String): List<Uri> {
            val documentSnapshot = BoardRepository.gettingImageList(productDocumentId)

            // Firestore에서 받은 문서가 null이 아니면 productSubImage 필드를 가져오기
            return if (documentSnapshot != null) {

                val subImageFileNames = documentSnapshot.get("boardImage") as? List<String> ?: emptyList()

                // 각 이미지 파일명에 대해 Firebase Storage에서 실제 이미지 URI를 가져오기
                subImageFileNames.map { fileName ->
                    // Firebase Storage에서 이미지 URI를 가져오는 함수 호출
                    gettingImage(fileName)
                }// 이미지 URI를 가져오는 함수 호출
            } else {
                // 문서가 없으면 빈 리스트 반환
                emptyList()
            }
        }

        // 이미지 데이터를 서버로 업로드 하는 메서드
        suspend fun uploadImage(sourceFilePath:String, serverFilePath:String){
            BoardRepository.uploadImage(sourceFilePath, serverFilePath)
        }

        // 글 데이터를 저장하는 메서드
        // 새롭게 추가된 문서의 id를 반환한다.
        suspend fun addBoardData(boardModel: BoardModel) : String{
            // VO 객체를 생성한다.
            val boardVO = boardModel.toBoardVO()
            // 저장한다.
            val documentId = BoardRepository.addBoardData(boardVO)
            return documentId
        }

        // 글의 문서 id를 통해 글 데이터를 가져온다.
        suspend fun selectBoardDataOneById(documentId:String) : BoardModel{
            // 글 데이터를 가져온다.
            val boardVO = BoardRepository.selectBoardDataOneById(documentId)
            // BoardModel객체를 생성한다.
            val boardModel = boardVO.toBoardModel(documentId)

            // 사용자 정보를 가져온다.
            val userVO = UserRepository.selectUserDataByUserDocumentIdOne(boardModel.boardWriteId)
            val userModel = userVO.toUserModel(boardModel.boardWriteId)
            // 닉네임을 담아준다.
            boardModel.boardWriterNickName = userModel.userName

            return boardModel
        }

        // 이미지 데이터를 가져온다.
        suspend fun gettingImage(imageFileName:String) : Uri {
            val imageUri = BoardRepository.gettingImage(imageFileName)
            return imageUri
        }

        // 글 목록을 가져오는 메서드
        suspend fun gettingBoardList() : MutableList<BoardModel>{
            // 글정보를 가져온다.
            val boardList = mutableListOf<BoardModel>()
            val resultList = BoardRepository.gettingBoardList()
            // 사용자 정보를 가져온다.
            val userList = UserRepository.selectUserDataAll()
            // 사용자 정보를 맵에 담는다.
            val userMap = mutableMapOf<String, String>()
            userList.forEach {
                val userDocumentId = it["user_document_id"] as String
                val userVO = it["user_vo"] as UserVO
                userMap[userDocumentId] = userVO.userName
            }

            resultList.forEach {
                val boardVO = it["boardVO"] as BoardVO
                val documentId = it["documentId"] as String
                val boardModel = boardVO.toBoardModel(documentId)
                boardModel.boardWriterNickName = userMap[boardModel.boardWriteId]!!
                boardList.add(boardModel)
            }

            return boardList
        }

        // 내가 쓴 글 목록을 가져오는 메서드
        // BoardService
        suspend fun gettingBoardList2(userDocumentId: String): MutableList<BoardModel> {
            val boardList = mutableListOf<BoardModel>()
            val resultList = BoardRepository.gettingBoardList()
            val userList = UserRepository.selectUserDataAll()

            val userMap = mutableMapOf<String, String>()
            userList.forEach {
                val userDocId = it["user_document_id"] as String
                val userVO = it["user_vo"] as UserVO
                userMap[userDocId] = userVO.userName
            }

            resultList.forEach {
                val boardVO = it["boardVO"] as BoardVO
                val documentId = it["documentId"] as String

                // boardWriteId가 shopActivity.userDocumentID와 같은 경우만 추가
                if (boardVO.boardWriteId == userDocumentId) {
                    val boardModel = boardVO.toBoardModel(documentId)
                    boardModel.boardWriterNickName = userMap[boardModel.boardWriteId] ?: "알수없음"
                    boardList.add(boardModel)
                }
            }

            return boardList
        }


        // 검색 결과를 반환하는 메서드
        suspend fun gettingBoardSearchList(keyword:String) : MutableList<BoardModel>{
            // 해당 게시판에 해당하는 글 데이터를 가져온다.
            val boardList = gettingBoardList()
            // 검색 결과를 담을 리스트
            val resultList = mutableListOf<BoardModel>()
            // 게시글의 수 만큼 반복한다.
            boardList.forEach {
                // 제목이나 내용에 검색어가 포함되어 있다면
                if(it.boardTitle.contains(keyword) or it.boardText.contains(keyword)){
                    // 객체를 리스트에 담는다.
                    resultList.add(it)
                }
            }
            // 반환한다.
            return resultList
        }


        // 글정보를 수정하는 메서드
        suspend fun updateBoardData(boardModel: BoardModel){
            // vo 객체에 담아준다.
            val boardVO = boardModel.toBoardVO()
            // 수정하는 메서드를 호출한다.
            BoardRepository.updateBoardData(boardVO, boardModel.boardDocumentId)
        }

        // 서버에서 이미지 파일을 삭제한다.
        suspend fun removeImageFile(imageFileName:String){
            BoardRepository.removeImageFile(imageFileName)
        }

        // 서버에서 글을 삭제한다.
        suspend fun deleteBoardData(boardDocumentId:String){
            BoardRepository.deleteBoardData(boardDocumentId)
        }
    }
}