package com.dbp.model;

/** DBP_USER */
public record Member(
        String memberId,
        String password,
        String nickname,
        String name,
        Integer age,
        String gender) {
}
