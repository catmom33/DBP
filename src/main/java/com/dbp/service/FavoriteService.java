package com.dbp.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dbp.model.Space;
import com.dbp.repository.FavoriteRepository;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;

    public FavoriteService(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    /** 즐겨찾기 토글. 추가되면 true, 해제되면 false */
    @Transactional
    public boolean toggle(String memberId, long spaceId) {
        if (favoriteRepository.exists(memberId, spaceId)) {
            favoriteRepository.delete(memberId, spaceId);
            return false;
        }
        favoriteRepository.insert(memberId, spaceId);
        return true;
    }

    @Transactional(readOnly = true)
    public boolean isFavorite(String memberId, long spaceId) {
        return favoriteRepository.exists(memberId, spaceId);
    }

    @Transactional(readOnly = true)
    public List<Space> getMyFavorites(String memberId) {
        return favoriteRepository.findSpacesByMember(memberId);
    }
}
