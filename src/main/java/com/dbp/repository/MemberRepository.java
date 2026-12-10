package com.dbp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.dbp.model.Member;
import com.dbp.model.Preference;

@Repository
public class MemberRepository {

    private final JdbcTemplate jdbc;

    public MemberRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Member> MEMBER_MAPPER = (rs, i) -> new Member(
            rs.getString("MEMBER_ID"),
            rs.getString("PASSWORD"),
            rs.getString("NICKNAME"),
            rs.getString("NAME"),
            rs.getObject("AGE") == null ? null : rs.getInt("AGE"),
            rs.getString("GENDER"));

    private static final RowMapper<Preference> PREF_MAPPER = (rs, i) -> new Preference(
            rs.getString("MEMBER_ID"),
            rs.getString("ATTRIBUTE_TYPE"),
            rs.getString("ATTRIBUTE_VALUE"));

    // ---------- DBP_USER ----------

    public int insert(Member m) {
        return jdbc.update(
                "INSERT INTO DBP_USER (MEMBER_ID, PASSWORD, NICKNAME, NAME, AGE, GENDER) VALUES (?,?,?,?,?,?)",
                m.memberId(), m.password(), m.nickname(), m.name(), m.age(), m.gender());
    }

    public Optional<Member> findById(String memberId) {
        List<Member> list = jdbc.query(
                "SELECT * FROM DBP_USER WHERE MEMBER_ID = ?", MEMBER_MAPPER, memberId);
        return list.stream().findFirst();
    }

    public boolean existsById(String memberId) {
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM DBP_USER WHERE MEMBER_ID = ?", Integer.class, memberId);
        return cnt != null && cnt > 0;
    }

    public int updateProfile(String memberId, String nickname, Integer age, String gender) {
        return jdbc.update(
                "UPDATE DBP_USER SET NICKNAME = ?, AGE = ?, GENDER = ? WHERE MEMBER_ID = ?",
                nickname, age, gender, memberId);
    }

    /** 선호정보/예약/리뷰/즐겨찾기는 ON DELETE CASCADE로 함께 삭제됨 */
    public int delete(String memberId) {
        return jdbc.update("DELETE FROM DBP_USER WHERE MEMBER_ID = ?", memberId);
    }

    // ---------- DBP_PREFERENCE ----------

    public List<Preference> findPreferences(String memberId) {
        return jdbc.query(
                "SELECT * FROM DBP_PREFERENCE WHERE MEMBER_ID = ? ORDER BY ATTRIBUTE_TYPE, ATTRIBUTE_VALUE",
                PREF_MAPPER, memberId);
    }

    public int insertPreference(Preference p) {
        return jdbc.update(
                "INSERT INTO DBP_PREFERENCE (MEMBER_ID, ATTRIBUTE_TYPE, ATTRIBUTE_VALUE) VALUES (?,?,?)",
                p.memberId(), p.attributeType(), p.attributeValue());
    }

    public int deletePreference(Preference p) {
        return jdbc.update(
                "DELETE FROM DBP_PREFERENCE WHERE MEMBER_ID = ? AND ATTRIBUTE_TYPE = ? AND ATTRIBUTE_VALUE = ?",
                p.memberId(), p.attributeType(), p.attributeValue());
    }
}
