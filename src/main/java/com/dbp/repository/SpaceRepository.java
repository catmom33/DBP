package com.dbp.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.dbp.model.Space;

@Repository
public class SpaceRepository {

    private final JdbcTemplate jdbc;

    public SpaceRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Space> MAPPER = (rs, i) -> new Space(
            rs.getLong("SPACE_ID"),
            rs.getString("SPACE_NAME"),
            rs.getString("SPACE_TYPE"),
            rs.getString("REGION"),
            rs.getLong("PRICE"),
            rs.getInt("CAPACITY"),
            rs.getString("DESCRIPTION"),
            rs.getDouble("AVG_RATING"));

    public Optional<Space> findById(long spaceId) {
        return jdbc.query("SELECT * FROM DBP_SPACE WHERE SPACE_ID = ?", MAPPER, spaceId)
                .stream().findFirst();
    }

    /** 조건은 null이면 무시. 평점 높은 순 */
    public List<Space> search(String region, String spaceType, String keyword,
                              Integer minCapacity, Long maxPrice) {
        StringBuilder sql = new StringBuilder("SELECT * FROM DBP_SPACE WHERE 1=1");
        List<Object> args = new ArrayList<>();

        if (region != null && !region.isBlank()) {
            sql.append(" AND REGION = ?");
            args.add(region);
        }
        if (spaceType != null && !spaceType.isBlank()) {
            sql.append(" AND SPACE_TYPE = ?");
            args.add(spaceType);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (SPACE_NAME LIKE ? OR DESCRIPTION LIKE ?)");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        if (minCapacity != null) {
            sql.append(" AND CAPACITY >= ?");
            args.add(minCapacity);
        }
        if (maxPrice != null) {
            sql.append(" AND PRICE <= ?");
            args.add(maxPrice);
        }
        sql.append(" ORDER BY AVG_RATING DESC, SPACE_ID");

        return jdbc.query(sql.toString(), MAPPER, args.toArray());
    }

    /** add_sequences.sql 의 DBP_SPACE_SEQ 필요 (공간 등록 기능이 있을 때만 사용) */
    public long insert(Space s) {
        Long id = jdbc.queryForObject("SELECT DBP_SPACE_SEQ.NEXTVAL FROM DUAL", Long.class);
        jdbc.update(
                "INSERT INTO DBP_SPACE (SPACE_ID, SPACE_NAME, SPACE_TYPE, REGION, PRICE, CAPACITY, DESCRIPTION) "
                        + "VALUES (?,?,?,?,?,?,?)",
                id, s.spaceName(), s.spaceType(), s.region(), s.price(), s.capacity(), s.description());
        return id;
    }
}