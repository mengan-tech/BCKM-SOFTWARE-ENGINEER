package edu.itc.shop.web;

import edu.itc.shop.domain.Review;
import edu.itc.shop.service.ReviewService;
import edu.itc.shop.web.dto.ReviewRequest;
import edu.itc.shop.web.dto.ReviewResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReviewController {

    private final ReviewService reviews;

    public ReviewController(ReviewService reviews) {
        this.reviews = reviews;
    }

    // authenticated: the author comes from the token, never from the request body
    @PostMapping("/api/reviews")
    public ResponseEntity<ReviewResponse> add(@Valid @RequestBody ReviewRequest request, Authentication authentication) {
        Review saved = reviews.add(authentication.getName(), request.productId(), request.stars(), request.text());
        return ResponseEntity.created(URI.create("/api/products/" + saved.getProductId() + "/reviews"))
                .body(ReviewResponse.from(saved));
    }

    // public (covered by GET /api/products/** permitAll)
    @GetMapping("/api/products/{id}/reviews")
    public List<ReviewResponse> forProduct(@PathVariable Long id) {
        return reviews.forProduct(id).stream().map(ReviewResponse::from).toList();
    }
}