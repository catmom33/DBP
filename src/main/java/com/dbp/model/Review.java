package com.dbp.model;

import java.time.LocalDateTime;

/** DBP_REVIEW */
public record Review(
        long reviewId,
        long reservationId,
        int rating,
        String reviewContent,
        LocalDateTime createdAt) {
}
