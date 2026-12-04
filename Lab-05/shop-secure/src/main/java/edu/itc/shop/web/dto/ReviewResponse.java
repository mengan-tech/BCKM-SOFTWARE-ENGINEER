package edu.itc.shop.web.dto;

import edu.itc.shop.domain.Review;

public record ReviewResponse(Long id, String author, int stars, String text) {

    public static ReviewResponse from(Review review) {
        return new ReviewResponse(review.getId(), review.getAuthor(), review.getStars(), review.getText());
    }
}