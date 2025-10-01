package com.capstone.firebase.vo

import com.capstone.firebase.model.BoardModel
import com.capstone.util.BoardState
import com.capstone.util.BoardType

class BoardVO {
    // 게시판 구분값
    var boardTypeValue = 0
    // 게시글 제목
    var boardTitle = ""
    // 작성자 구분값
    var boardWriteId = ""
    // 메인 이미지
    var boardMainImage = ""
    // 게시글 내용
    var boardText = ""
    // 시간
    var boardTimeStamp = 0L
    // 상태
    var boardState = 0
    // 사진
    var boardImage = mutableListOf<String?>()

    fun toBoardModel(boardDocumentId:String) : BoardModel {
        val boardModel = BoardModel()

        boardModel.boardDocumentId = boardDocumentId
        boardModel.boardTitle = boardTitle
        boardModel.boardWriteId = boardWriteId
        boardModel.boardText = boardText
        boardModel.boardTimeStamp = boardTimeStamp
        boardModel.boardMainImage = boardMainImage


        when(boardTypeValue){
            BoardType.BOARD_TYPE_1.number -> boardModel.boardTypeValue = BoardType.BOARD_TYPE_1
            BoardType.BOARD_TYPE_2.number -> boardModel.boardTypeValue = BoardType.BOARD_TYPE_2
            BoardType.BOARD_TYPE_3.number -> boardModel.boardTypeValue = BoardType.BOARD_TYPE_3
            BoardType.BOARD_TYPE_4.number -> boardModel.boardTypeValue = BoardType.BOARD_TYPE_4
        }

        when(boardState){
            BoardState.BOARD_STATE_NORMAL.number -> boardModel.boardState = BoardState.BOARD_STATE_NORMAL
            BoardState.BOARD_STATE_DELETE.number -> boardModel.boardState = BoardState.BOARD_STATE_DELETE
        }


        boardModel.boardImage = mutableListOf()


        return boardModel
    }
}