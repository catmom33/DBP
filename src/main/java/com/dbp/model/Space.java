package com.dbp.model;

/** DBP_SPACE */
public record Space(
        long spaceId,
        String spaceName,
        String spaceType,
        String region,
        long price,
        int capacity,
        String description,
        double avgRating) {
}
