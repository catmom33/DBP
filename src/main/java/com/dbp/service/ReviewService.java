package com.dbp.service;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dbp.exception.BusinessException;
import com.dbp.exception.OracleErrorTranslator;
import com.dbp.model.Reservation;
import com.dbp.model.ReviewView;
import com.dbp.repository.ReservationRepository;
import com.dbp.repository.ReviewRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;

    public ReviewService(ReviewRepository reviewRepository, ReservationRepository reservationRepository) {
        this.reviewRepository = reviewRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * 리뷰 작성. '이용완료' 예약만 가능(TRG_REVIEW_AVG_RATING 검사),
     * 작성 후 공간 평균 평점은 트리거가 자동 갱신한다.
     */
    @Transactional
    public long write(String memberId, long reservationId, int rating, String content) {
        if (rating < 1 || rating > 5) {
            throw new BusinessException("평점은 1~5점이어야 합니다.");
        }
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BusinessException("예약 정보를 찾을 수 없습니다."));
        if (!r.memberId().equals(memberId)) {
            throw new BusinessException("본인의 예약에만 리뷰를 작성할 수 있습니다.");
        }
        try {
            return reviewRepository.insert(reservationId, rating, content);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("이미 리뷰를 작성한 예약입니다.", e);
        } catch (DataAccessException e) {
            throw OracleErrorTranslator.translate(e);
        }
    }

    @Transactional
    public void edit(String memberId, long reviewId, int rating, String content) {
        checkOwner(reviewId, memberId);
        if (rating < 1 || rating > 5) {
            throw new BusinessException("평점은 1~5점이어야 합니다.");
        }
        try {
            reviewRepository.update(reviewId, rating, content);
        } catch (DataAccessException e) {
            throw OracleErrorTranslator.translate(e);
        }
    }

    @Transactional
    public void delete(String memberId, long reviewId) {
        checkOwner(reviewId, memberId);
        reviewRepository.delete(reviewId);
    }

    @Transactional(readOnly = true)
    public List<ReviewView> getMyReviews(String memberId) {
        return reviewRepository.findByMemberId(memberId);
    }

    private void checkOwner(long reviewId, String memberId) {
        if (!reviewRepository.isOwnedBy(reviewId, memberId)) {
            throw new BusinessException("본인이 작성한 리뷰만 수정/삭제할 수 있습니다.");
        }
    }
}
