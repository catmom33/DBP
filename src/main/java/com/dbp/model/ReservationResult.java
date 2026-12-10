package com.dbp.model;

/** PROC_CREATE_RESERVATION 의 OUT 파라미터 3개 */
public record ReservationResult(
        long reservationId,
        long paymentAmount,
        String result) {
}
