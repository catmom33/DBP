package com.dbp.web;

/** 세션에 저장하는 로그인 정보 (비밀번호는 저장하지 않음) */
public record LoginMember(String memberId, String nickname) {

    public static final String SESSION_KEY = "loginMember";
}
