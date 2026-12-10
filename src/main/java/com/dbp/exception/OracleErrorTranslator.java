package com.dbp.exception;

import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.dao.DataAccessException;

/**
 * 프로시저/트리거의 RAISE_APPLICATION_ERROR(-20001 ~ -20012)는
 * SQLException 메시지에 "ORA-20004: 예약 시간이 중복됩니다." 형태로 담겨 온다.
 * 이 메시지만 뽑아 BusinessException으로 바꾼다.
 *
 *  -20001 예약 시간이 올바르지 않습니다.        (트리거)
 *  -20002 공간 수용 인원을 초과했습니다.        (트리거)
 *  -20003 예약 취소는 24시간 전까지만 가능합니다. (트리거)
 *  -20004 예약 시간이 중복됩니다.              (트리거)
 *  -20005 이용 완료된 예약만 리뷰를 작성할 수 있습니다. (트리거)
 *  -20010 예약 날짜와 시간을 입력해야 합니다.    (프로시저)
 *  -20011 예약 시간이 올바르지 않습니다.        (프로시저)
 *  -20012 공간 정보가 없습니다.                (프로시저)
 */
public final class OracleErrorTranslator {

    private static final Pattern APP_ERROR = Pattern.compile("ORA-20\\d{3}:\\s*([^\\r\\n]+)");

    private OracleErrorTranslator() {
    }

    /** 사용자 정의 오류면 BusinessException, 아니면 원래 예외를 그대로 반환 */
    public static RuntimeException translate(DataAccessException e) {
        Throwable t = e;
        while (t != null) {
            if (t instanceof SQLException se && se.getMessage() != null) {
                Matcher m = APP_ERROR.matcher(se.getMessage());
                if (m.find()) {
                    return new BusinessException(m.group(1).trim(), e);
                }
            }
            t = t.getCause();
        }
        return e;
    }
}
