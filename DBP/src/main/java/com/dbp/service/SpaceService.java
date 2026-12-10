package com.dbp.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dbp.exception.BusinessException;
import com.dbp.model.ReviewView;
import com.dbp.model.Space;
import com.dbp.repository.ReviewRepository;
import com.dbp.repository.SpaceRepository;

@Service
public class SpaceService {

    private final SpaceRepository spaceRepository;
    private final ReviewRepository reviewRepository;

    public SpaceService(SpaceRepository spaceRepository, ReviewRepository reviewRepository) {
        this.spaceRepository = spaceRepository;
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public List<Space> search(String region, String spaceType, String keyword,
                              Integer minCapacity, Long maxPrice) {
        return spaceRepository.search(region, spaceType, keyword, minCapacity, maxPrice);
    }

    @Transactional(readOnly = true)
    public Space getSpace(long spaceId) {
        return spaceRepository.findById(spaceId)
                .orElseThrow(() -> new BusinessException("공간 정보가 없습니다."));
    }

    @Transactional(readOnly = true)
    public List<ReviewView> getReviews(long spaceId) {
        return reviewRepository.findBySpaceId(spaceId);
    }
}
