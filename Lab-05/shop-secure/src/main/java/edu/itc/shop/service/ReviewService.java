package edu.itc.shop.service;

import edu.itc.shop.domain.Product;
import edu.itc.shop.domain.Review;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.repository.ReviewRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviews;
    private final ProductRepository products;

    public ReviewService(ReviewRepository reviews, ProductRepository products) {
        this.reviews = reviews;
        this.products = products;
    }

    public Review add(String author, Long productId, int stars, String text) {
        if (!products.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }
        return reviews.save(new Review(productId, author, stars, text));
    }

    @Transactional(readOnly = true)
    public Product product(Long productId) {
        return products.findById(productId).orElseThrow(() -> new ProductNotFoundException(productId));
    }

    @Transactional(readOnly = true)
    public List<Review> forProduct(Long productId) {
        if (!products.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }
        return reviews.findByProductIdOrderByIdAsc(productId);
    }
}