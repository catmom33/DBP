package com.dbp.service;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dbp.exception.BusinessException;
import com.dbp.exception.OracleErrorTranslator;
import com.dbp.model.Reservation;
import com.dbp.model.ReservationResult;
import com.dbp.model.ReservationView;
import com.dbp.repository.ReservationRepository;

@Service
public class ReservationService {

    private static final Pattern HHMM = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");

    private final ReservationRepository reservationRepository;

    public ReservationService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    /**
     * 예약 생성: PROC_CREATE_RESERVATION 호출.
     * 수용 인원 초과·시간 중복은 TRG_RESERVATION_CHECK가 검사하고,
     * 오류는 BusinessException(화면용 메시지)으로 변환된다.
     */
    @Transactional
    public ReservationResult reserve(String memberId, long spaceId, LocalDate useDate,
                                     String startTime, String endTime, int peopleCount) {
        if (useDate == null || startTime == null || endTime == null
                || !HHMM.matcher(startTime).matches() || !HHMM.matcher(endTime).matches()) {
            throw new BusinessException("예약 날짜와 시간(HH:mm)을 올바르게 입력해야 합니다.");
        }
        if (peopleCount <= 0) {
            throw new BusinessException("인원은 1명 이상이어야 합니다.");
        }
        try {
            return reservationRepository.createByProcedure(
                    memberId, spaceId, useDate, startTime, endTime, peopleCount);
        } catch (DataAccessException e) {
            throw OracleErrorTranslator.translate(e);
        }
    }

    /** 예약 취소: 24시간 전까지만 가능 (트리거가 검사) */
    @Transactional
    public void cancel(long reservationId, String memberId) {
        try {
            int rows = reservationRepository.updateStatus(reservationId, memberId, "예약취소");
            if (rows == 0) {
                throw new BusinessException("취소할 예약을 찾을 수 없습니다.");
            }
        } catch (DataAccessException e) {
            throw OracleErrorTranslator.translate(e);
        }
    }

    /** 시연/관리용: 이용완료 처리 (이래야 리뷰 작성 가능). 본인 예약만 허용 */
    @Transactional
    public void markCompleted(long reservationId, String memberId) {
        getMyReservationView(reservationId, memberId);
        reservationRepository.updateStatusByAdmin(reservationId, "이용완료");
    }

    @Transactional(readOnly = true)
    public List<Reservation> getMyReservations(String memberId) {
        return reservationRepository.findByMemberId(memberId);
    }

    @Transactional(readOnly = true)
    public List<ReservationView> getMyReservationViews(String memberId) {
        return reservationRepository.findViewsByMemberId(memberId);
    }

    /** 본인 예약 한 건 조회 (리뷰 작성 화면 등) */
    @Transactional(readOnly = true)
    public ReservationView getMyReservationView(long reservationId, String memberId) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BusinessException("예약 정보를 찾을 수 없습니다."));
        if (!r.memberId().equals(memberId)) {
            throw new BusinessException("본인의 예약만 조회할 수 있습니다.");
        }
        return reservationRepository.findViewById(reservationId)
                .orElseThrow(() -> new BusinessException("예약 정보를 찾을 수 없습니다."));
    }

    @Transactional(readOnly = true)
    public List<Reservation> getSpaceSchedule(long spaceId, LocalDate date) {
        return reservationRepository.findActiveBySpaceAndDate(spaceId, date);
    }
}
