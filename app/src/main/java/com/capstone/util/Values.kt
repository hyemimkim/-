package com.capstone.util

// 로그인 결과 값
enum class LoginResult(val number: Int, val str: String) {
    LOGIN_RESULT_SUCCESS(1, "로그인 성공"),
    LOGIN_RESULT_ID_NOT_EXIST(2, "존재하지 않는 아이디"),
    LOGIN_RESULT_PASSWORD_INCORRECT(3, "잘못된 비밀번호"),
    LOGIN_RESULT_SIGN_OUT_MEMBER(4, "탈퇴한 회원"),
}

// 팁 게시판 카테고리 구분 값
enum class BoardType(val number:Int, val str:String){
    // 전체 게시판
    BOARD_TYPE_ALL(0, "전체게시판"),
    // 교육
    BOARD_TYPE_1(1, "교육게시판"),
    // 생활
    BOARD_TYPE_2(2, "유머게시판"),
    // 예술/문화
    BOARD_TYPE_3(3, "시사게시판"),
    // 기타
    BOARD_TYPE_4(4, "운동게시판")
}

// 팁 게시글 상태
enum class BoardState(val number:Int, val str:String){
    // 정상
    BOARD_STATE_NORMAL(1, "정상"),
    // 삭제
    BOARD_STATE_DELETE(2, "삭제"),
}

// 팁 게시판 댓글 상태
enum class ReplyState(val number:Int, val str:String){
    // 정상
    REPLY_STATE_NORMAL(1, "정상"),
    // 삭제
    REPLY_STATE_DELETE(2, "삭제")
}

// 리뷰 상태
enum class ReviewState(val number:Int, val str:String){
    // 정상
    REVIEW_STATE_NORMAL(1, "정상"),
    // 삭제
    REVIEW_STATE_DELETE(2, "삭제")
}

// 기부 게시판 카테고리
enum class HomeCategory(val number:Int,val str:String) {
    //기본값
    HOME_CATEGORY_DEFAULT(0, "전체"),

    HOME_CATEGORY_IT(1, "IT"),

    HOME_CATEGORY_DESIGN(2, "디자인"),

    HOME_CATEGORY_DOC(3, "문서작업"),

    HOME_CATEGORY_LES(4, "과외/레슨"),

    HOME_CATEGORY_SER(5, "생활서비스"),

    HOME_CATEGORY_ETC(6, "기타")
}

// 내 글
enum class MyWriting(val number:Int, val str:String){
    // 정상
    MY_WRITING_HOME(1, "기부 게시판"),
    // 삭제
    MY_WRITING_TIP(2, "팁 게시판"),
}

// 내 리뷰
enum class MyReWriting(val number:Int, val str:String){
    // 정상
    MY_RE_WRITING_HOME(1, "작성 가능한 리뷰"),
    // 삭제
    MY_RE_WRITING_TIP(2, "내 리뷰"),
}


// 기부 게시글 상태
enum class HomeState(val number:Int, val str:String){
    // 정상
    HOME_STATE_NORMAL(1, "정상"),
    // 삭제
    HOME_STATE_DELETE(2, "삭제"),
}

// 전국인지 지역 한정인지
enum class HomeType(val number:Int, val str:String){
    // 정상
    HOME_TYPE_1(1, "전국"),
    // 지역한정
    HOME_TYPE_2(2, "지역")
}
