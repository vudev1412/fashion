package vn.fashion.backend_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fashion.backend_service.model.request.ReviewRequest;
import vn.fashion.backend_service.model.response.ReviewResponse;
import vn.fashion.backend_service.service.ReviewService;
import vn.fashion.backend_service.util.annotation.ApiMessage;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @ApiMessage("Tạo đánh giá thành công")
    public ResponseEntity<ReviewResponse> create(@Valid @RequestBody ReviewRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(req));
    }

    @GetMapping("/product/{productId}")
    @ApiMessage("Lấy đánh giá theo sản phẩm thành công")
    public ResponseEntity<Page<ReviewResponse>> getByProduct(@PathVariable Long productId, Pageable pageable) {
        return ResponseEntity.ok(reviewService.getByProduct(productId, pageable));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xóa đánh giá thành công")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.ok(null);
    }
}