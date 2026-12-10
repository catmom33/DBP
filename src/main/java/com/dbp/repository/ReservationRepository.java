package com.dbp.repository;

import java.sql.Date;
import java.sql.Types;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.dbp.model.Reservation;
import com.dbp.model.ReservationResult;
import com.dbp.model.ReservationView;

@Repository
public class ReservationRepository {

    private final JdbcTemplate jdbc;

    public ReservationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Reservation> MAPPER = (rs, i) -> new Reservation(
            rs.getLong("RESERVATION_ID"),
            rs.getString("MEMBER_ID"),
            rs.getLong("SPACE_ID"),
            rs.getTimestamp("RESERVED_AT").toLocalDateTime(),
            rs.getTimestamp("START_TIME").toLocalDateTime(),
            rs.getTimestamp("END_TIME").toLocalDateTime(),
            rs.getInt("PEOPLE_COUNT"),
            rs.getLong("PAYMENT_AMOUNT"),
            rs.getString("STATUS"));

    private static final String VIEW_SQL =
            "SELECT RES.RESERVATION_ID, RES.SPACE_ID, S.SPACE_NAME, RES.START_TIME, RES.END_TIME, "
                    + "RES.PEOPLE_COUNT, RES.PAYMENT_AMOUNT, RES.STATUS, RV.REVIEW_ID "
                    + "FROM DBP_RESERVATION RES "
                    + "JOIN DBP_SPACE S ON S.SPACE_ID = RES.SPACE_ID "
                    + "LEFT JOIN DBP_REVIEW RV ON RV.RESERVATION_ID = RES.RESERVATION_ID ";

    private static final RowMapper<ReservationView> VIEW_MAPPER = (rs, i) -> {
        long reviewId = rs.getLong("REVIEW_ID");
        Long reviewIdOrNull = rs.wasNull() ? null : reviewId;
        return new ReservationView(
                rs.getLong("RESERVATION_ID"),
                rs.getLong("SPACE_ID"),
                rs.getString("SPACE_NAME"),
                rs.getTimestamp("START_TIME").toLocalDateTime(),
                rs.getTimestamp("END_TIME").toLocalDateTime(),
                rs.getInt("PEOPLE_COUNT"),
                rs.getLong("PAYMENT_AMOUNT"),
                rs.getString("STATUS"),
                reviewIdOrNull);
    };

    /**
     * PROC_CREATE_RESERVATION 호출.
     * 트리거(수용 인원, 시간 중복)·프로시저 오류는 DataAccessException(원인: SQLException ORA-20xxx)으로 올라온다.
     *
     * @param startTime "HH:mm" (예: "14:00")
     * @param endTime   "HH:mm" (예: "16:00")
     */
    public ReservationResult createByProcedure(String memberId, long spaceId, LocalDate useDate,
                                               String startTime, String endTime, int peopleCount) {
        return jdbc.execute("{call PROC_CREATE_RESERVATION(?,?,?,?,?,?,?,?,?)}",
                (CallableStatementCallback<ReservationResult>) cs -> {
                    cs.setString(1, memberId);
                    cs.setLong(2, spaceId);
                    cs.setDate(3, Date.valueOf(useDate));
                    cs.setString(4, startTime);
                    cs.setString(5, endTime);
                    cs.setInt(6, peopleCount);
                    cs.registerOutParameter(7, Types.NUMERIC);   // P_RESERVATION_ID
                    cs.registerOutParameter(8, Types.NUMERIC);   // P_PAYMENT_AMOUNT
                    cs.registerOutParameter(9, Types.VARCHAR);   // P_RESULT
                    cs.execute();
                    return new ReservationResult(cs.getLong(7), cs.getLong(8), cs.getString(9));
                });
    }

    public Optional<Reservation> findById(long reservationId) {
        return jdbc.query("SELECT * FROM DBP_RESERVATION WHERE RESERVATION_ID = ?", MAPPER, reservationId)
                .stream().findFirst();
    }

    public List<Reservation> findByMemberId(String memberId) {
        return jdbc.query(
                "SELECT * FROM DBP_RESERVATION WHERE MEMBER_ID = ? ORDER BY START_TIME DESC",
                MAPPER, memberId);
    }

    /** 내 예약 화면용 (공간 이름, 리뷰 작성 여부 포함) */
    public List<ReservationView> findViewsByMemberId(String memberId) {
        return jdbc.query(VIEW_SQL + "WHERE RES.MEMBER_ID = ? ORDER BY RES.START_TIME DESC",
                VIEW_MAPPER, memberId);
    }

    public Optional<ReservationView> findViewById(long reservationId) {
        return jdbc.query(VIEW_SQL + "WHERE RES.RESERVATION_ID = ?", VIEW_MAPPER, reservationId)
                .stream().findFirst();
    }

    /** 특정 공간의 예약 현황(예약 화면에서 이미 찬 시간대 표시용) */
    public List<Reservation> findActiveBySpaceAndDate(long spaceId, LocalDate date) {
        return jdbc.query(
                "SELECT * FROM DBP_RESERVATION WHERE SPACE_ID = ? AND STATUS = '예약완료' "
                        + "AND START_TIME >= ? AND START_TIME < ? ORDER BY START_TIME",
                MAPPER, spaceId, Date.valueOf(date), Date.valueOf(date.plusDays(1)));
    }

    /**
     * 상태 변경. '예약취소'로 바꿀 때 24시간 제한은 트리거(TRG_RESERVATION_CHECK)가 검사한다.
     * 본인 예약만 바꾸도록 memberId를 함께 조건으로 건다.
     */
    public int updateStatus(long reservationId, String memberId, String newStatus) {
        return jdbc.update(
                "UPDATE DBP_RESERVATION SET STATUS = ? WHERE RESERVATION_ID = ? AND MEMBER_ID = ?",
                newStatus, reservationId, memberId);
    }

    /** 시연/관리용: 예약완료 → 이용완료 (회원 조건 없음) */
    public int updateStatusByAdmin(long reservationId, String newStatus) {
        return jdbc.update(
                "UPDATE DBP_RESERVATION SET STATUS = ? WHERE RESERVATION_ID = ?",
                newStatus, reservationId);
    }
}
