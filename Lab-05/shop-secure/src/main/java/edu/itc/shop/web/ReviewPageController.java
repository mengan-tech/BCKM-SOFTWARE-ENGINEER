package edu.itc.shop.web;

import edu.itc.shop.service.ReviewService;
import edu.itc.shop.web.dto.ReviewResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Tiny server-rendered page for the stored-XSS demo (template: templates/reviews.html)
@Controller
public class ReviewPageController {

    private final ReviewService reviews;

    public ReviewPageController(ReviewService reviews) {
        this.reviews = reviews;
    }

    @GetMapping("/products/{id}/reviews.html")
    public String page(@PathVariable Long id, Model model) {
        model.addAttribute("product", reviews.product(id));
        model.addAttribute("reviews", reviews.forProduct(id).stream().map(ReviewResponse::from).toList());
        return "reviews";
    }
}