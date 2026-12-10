package com.dbp.model;

import java.time.LocalDateTime;

/** DBP_RESERVATION (STATUS: 예약완료 / 이용완료 / 예약취소) */
public record Reservation(
        long reservationId,
        String memberId,
        long spaceId,
        LocalDateTime reservedAt,
        LocalDateTime startTime,
        LocalDateTime endTime,
        int peopleCount,
        long paymentAmount,
        String status) {
}
