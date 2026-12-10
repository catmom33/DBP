package com.dbp.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.dbp.model.ReviewView;

@Repository
public class ReviewRepository {

    private final JdbcTemplate jdbc;

    public ReviewRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String VIEW_SQL =
            "SELECT R.REVIEW_ID, RES.SPACE_ID, S.SPACE_NAME, U.NICKNAME, R.RATING, R.REVIEW_CONTENT, R.CREATED_AT "
                    + "FROM DBP_REVIEW R "
                    + "JOIN DBP_RESERVATION RES ON R.RESERVATION_ID = RES.RESERVATION_ID "
                    + "JOIN DBP_SPACE S ON S.SPACE_ID = RES.SPACE_ID "
                    + "JOIN DBP_USER U ON U.MEMBER_ID = RES.MEMBER_ID ";

    private static final RowMapper<ReviewView> VIEW_MAPPER = (rs, i) -> new ReviewView(
            rs.getLong("REVIEW_ID"),
            rs.getLong("SPACE_ID"),
            rs.getString("SPACE_NAME"),
            rs.getString("NICKNAME"),
            rs.getInt("RATING"),
            rs.getString("REVIEW_CONTENT"),
            rs.getTimestamp("CREATED_AT").toLocalDateTime());

    /**
     * add_sequences.sql 의 DBP_REVIEW_SEQ 필요.
     * 이용완료 검사는 TRG_REVIEW_AVG_RATING, 평균 평점 갱신도 같은 트리거가 처리한다.
     */
    public long insert(long reservationId, int rating, String content) {
        Long id = jdbc.queryForObject("SELECT DBP_REVIEW_SEQ.NEXTVAL FROM DUAL", Long.class);
        jdbc.update(
                "INSERT INTO DBP_REVIEW (REVIEW_ID, RESERVATION_ID, RATING, REVIEW_CONTENT) VALUES (?,?,?,?)",
                id, reservationId, rating, content);
        return id;
    }

    public int delete(long reviewId) {
        return jdbc.update("DELETE FROM DBP_REVIEW WHERE REVIEW_ID = ?", reviewId);
    }

    public List<ReviewView> findBySpaceId(long spaceId) {
        return jdbc.query(VIEW_SQL + "WHERE RES.SPACE_ID = ? ORDER BY R.CREATED_AT DESC",
                VIEW_MAPPER, spaceId);
    }

    public List<ReviewView> findByMemberId(String memberId) {
        return jdbc.query(VIEW_SQL + "WHERE RES.MEMBER_ID = ? ORDER BY R.CREATED_AT DESC",
                VIEW_MAPPER, memberId);
    }

    /** 리뷰 소유자 확인용 (리뷰 → 예약 → 회원) */
    public boolean isOwnedBy(long reviewId, String memberId) {
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM DBP_REVIEW R JOIN DBP_RESERVATION RES ON R.RESERVATION_ID = RES.RESERVATION_ID "
                        + "WHERE R.REVIEW_ID = ? AND RES.MEMBER_ID = ?",
                Integer.class, reviewId, memberId);
        return cnt != null && cnt > 0;
    }
}
