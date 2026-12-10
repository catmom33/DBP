package com.dbp.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.dbp.model.Space;

@Repository
public class FavoriteRepository {

    private final JdbcTemplate jdbc;

    public FavoriteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Space> SPACE_MAPPER = (rs, i) -> new Space(
            rs.getLong("SPACE_ID"),
            rs.getString("SPACE_NAME"),
            rs.getString("SPACE_TYPE"),
            rs.getString("REGION"),
            rs.getLong("PRICE"),
            rs.getInt("CAPACITY"),
            rs.getString("DESCRIPTION"),
            rs.getDouble("AVG_RATING"));

    public boolean exists(String memberId, long spaceId) {
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM DBP_FAVORITE WHERE MEMBER_ID = ? AND SPACE_ID = ?",
                Integer.class, memberId, spaceId);
        return cnt != null && cnt > 0;
    }

    public int insert(String memberId, long spaceId) {
        return jdbc.update("INSERT INTO DBP_FAVORITE (MEMBER_ID, SPACE_ID) VALUES (?,?)", memberId, spaceId);
    }

    public int delete(String memberId, long spaceId) {
        return jdbc.update("DELETE FROM DBP_FAVORITE WHERE MEMBER_ID = ? AND SPACE_ID = ?", memberId, spaceId);
    }

    /** 즐겨찾기한 공간 목록 */
    public List<Space> findSpacesByMember(String memberId) {
        return jdbc.query(
                "SELECT S.* FROM DBP_SPACE S JOIN DBP_FAVORITE F ON S.SPACE_ID = F.SPACE_ID "
                        + "WHERE F.MEMBER_ID = ? ORDER BY S.SPACE_NAME",
                SPACE_MAPPER, memberId);
    }
}
