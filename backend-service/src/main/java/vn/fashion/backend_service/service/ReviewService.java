package vn.fashion.backend_service.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fashion.backend_service.model.request.ReviewRequest;
import vn.fashion.backend_service.model.response.ReviewResponse;

public interface ReviewService {
    ReviewResponse create(ReviewRequest req);
    Page<ReviewResponse> getByProduct(Long productId, Pageable pageable);
    void delete(Long id);
}