package com.dbp.model;

import java.time.LocalDateTime;

/** 내 예약 화면용: 예약 + 공간 이름 + 작성한 리뷰 ID(없으면 null) */
public record ReservationView(
        long reservationId,
        long spaceId,
        String spaceName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        int peopleCount,
        long paymentAmount,
        String status,
        Long reviewId) {
}
