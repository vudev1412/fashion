package vn.fashion.backend_service.model.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import vn.fashion.backend_service.common.ProductStatus;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ProductRequest {

    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    private String description;

    @NotNull(message = "Giá không được để trống")
    private Double price;

    @NotNull(message = "Danh mục không được để trống")
    private Long categoryId;

    private ProductStatus status = ProductStatus.ACTIVE;

    @Valid
    private List<ProductImageRequest> images = new ArrayList<>();

    @Valid
    private List<ProductVariantRequest> variants = new ArrayList<>();
}
