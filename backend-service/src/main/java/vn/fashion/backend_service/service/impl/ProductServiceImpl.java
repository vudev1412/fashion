package vn.fashion.backend_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fashion.backend_service.exception.BadRequestException;
import vn.fashion.backend_service.exception.ResourceNotFoundException;
import vn.fashion.backend_service.model.Category;
import vn.fashion.backend_service.model.Product;
import vn.fashion.backend_service.model.ProductImage;
import vn.fashion.backend_service.model.ProductVariant;
import vn.fashion.backend_service.model.request.ProductRequest;
import vn.fashion.backend_service.model.response.ProductResponse;
import vn.fashion.backend_service.repository.CategoryRepository;
import vn.fashion.backend_service.repository.ProductRepository;
import vn.fashion.backend_service.repository.ProductVariantRepository;
import vn.fashion.backend_service.service.ProductService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductVariantRepository productVariantRepository;

    @Override
    @Transactional
    public ProductResponse create(ProductRequest req) {
        Category category = findCategory(req.getCategoryId());


        Product product = new Product();
        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setPrice(req.getPrice());
        product.setStatus(req.getStatus());
        product.setCategory(category);
        product = productRepository.saveAndFlush(product);

        attachImages(product, req);
        attachVariants(product, req);

        return toResponse(productRepository.findByIdWithDetails(product.getId()).get());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return toResponse(findProductWithDetails(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAll(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(p -> toResponse(productRepository.findByIdWithDetails(p.getId()).orElse(p)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable)
                .map(p -> toResponse(productRepository.findByIdWithDetails(p.getId()).orElse(p)));
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest req) {
        Product product = findProductWithDetails(id);
        Category category = findCategory(req.getCategoryId());

        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setPrice(req.getPrice());
        product.setStatus(req.getStatus());
        product.setCategory(category);

        // Xóa images và variants cũ trước
        product.getImages().clear();
        product.getVariants().clear();
        productRepository.saveAndFlush(product); // flush để xóa thật sự trước khi thêm mới

        // Validate SKU sau khi đã xóa variants cũ
        validateSkus(req);

        attachImages(product, req);
        attachVariants(product, req);

        return toResponse(productRepository.findByIdWithDetails(id).get());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Sản phẩm không tồn tại với id: " + id);
        }
        productRepository.deleteById(id);
    }

    // ============ PRIVATE HELPER ============

    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Danh mục không tồn tại với id: " + categoryId));
    }

    private Product findProductWithDetails(Long id) {
        return productRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại với id: " + id));
    }

    private void validateSkus(ProductRequest req) {
        req.getVariants().forEach(v -> {
            if (productVariantRepository.existsBySku(v.getSku())) {
                throw new BadRequestException("SKU '" + v.getSku() + "' đã tồn tại");
            }
        });
    }

    private void attachImages(Product product, ProductRequest req) {
        List<ProductImage> images = req.getImages().stream().map(i -> {
            ProductImage img = new ProductImage();
            img.setImageUrl(i.getImageUrl());
            img.setIsThumbnail(i.getIsThumbnail());
            img.setProduct(product);
            return img;
        }).toList();
        product.getImages().addAll(images);
    }

    private void attachVariants(Product product, ProductRequest req) {
        List<ProductVariant> variants = req.getVariants().stream().map(v -> {
            ProductVariant variant = new ProductVariant();
            variant.setSku(v.getSku());
            variant.setSize(v.getSize());
            variant.setColor(v.getColor());
            variant.setPrice(v.getPrice());
            variant.setQuantity(v.getQuantity());
            variant.setProduct(product);
            return variant;
        }).toList();
        product.getVariants().addAll(variants);
    }

    private ProductResponse toResponse(Product p) {
        ProductResponse res = new ProductResponse();
        res.setId(p.getId());
        res.setName(p.getName());
        res.setDescription(p.getDescription());
        res.setPrice(p.getPrice());
        res.setStatus(p.getStatus());

        if (p.getCategory() != null) {
            ProductResponse.CategoryInfo cat = new ProductResponse.CategoryInfo();
            cat.setId(p.getCategory().getId());
            cat.setName(p.getCategory().getName());
            res.setCategory(cat);
        }

        res.setImages(p.getImages().stream().map(i -> {
            ProductResponse.ImageInfo info = new ProductResponse.ImageInfo();
            info.setId(i.getId());
            info.setImageUrl(i.getImageUrl());
            info.setIsThumbnail(i.getIsThumbnail());
            return info;
        }).toList());

        res.setVariants(p.getVariants().stream().map(v -> {
            ProductResponse.VariantInfo info = new ProductResponse.VariantInfo();
            info.setId(v.getId());
            info.setSize(v.getSize());
            info.setColor(v.getColor());
            info.setSku(v.getSku());
            info.setPrice(v.getPrice());
            info.setQuantity(v.getQuantity());
            return info;
        }).toList());

        return res;
    }
}