package com.dbp.model;

import java.time.LocalDateTime;

/** 리뷰 화면용: 리뷰 + 공간 이름 + 작성자 닉네임 */
public record ReviewView(
        long reviewId,
        long spaceId,
        String spaceName,
        String writerNickname,
        int rating,
        String reviewContent,
        LocalDateTime createdAt) {
}
