package vn.fashion.backend_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fashion.backend_service.exception.BadRequestException;
import vn.fashion.backend_service.exception.ResourceNotFoundException;
import vn.fashion.backend_service.model.Product;
import vn.fashion.backend_service.model.Review;
import vn.fashion.backend_service.model.User;
import vn.fashion.backend_service.model.request.ReviewRequest;
import vn.fashion.backend_service.model.response.ReviewResponse;
import vn.fashion.backend_service.repository.ProductRepository;
import vn.fashion.backend_service.repository.ReviewRepository;
import vn.fashion.backend_service.repository.UserRepository;
import vn.fashion.backend_service.service.ReviewService;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public ReviewResponse create(ReviewRequest req) {
        if (reviewRepository.existsByUserIdAndProductId(req.getUserId(), req.getProductId())) {
            throw new BadRequestException("Bạn đã đánh giá sản phẩm này rồi");
        }

        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User không tồn tại với id: " + req.getUserId()));

        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại với id: " + req.getProductId()));

        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(req.getRating());
        review.setComment(req.getComment());

        return toResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getByProduct(Long productId, Pageable pageable) {
        return reviewRepository.findByProductId(productId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new ResourceNotFoundException("Review không tồn tại với id: " + id);
        }
        reviewRepository.deleteById(id);
    }

    private ReviewResponse toResponse(Review r) {
        ReviewResponse res = new ReviewResponse();
        res.setId(r.getId());
        res.setUserId(r.getUser().getId());
        res.setUserName(r.getUser().getName());
        res.setProductId(r.getProduct().getId());
        res.setRating(r.getRating());
        res.setComment(r.getComment());
        return res;
    }
}