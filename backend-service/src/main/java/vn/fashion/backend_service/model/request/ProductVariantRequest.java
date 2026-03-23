package vn.fashion.backend_service.model.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductVariantRequest {

    private String size;
    private String color;

    @NotBlank(message = "SKU không được để trống")
    private String sku;

    @NotNull(message = "Giá variant không được để trống")
    private Double price;

    @Min(value = 0, message = "Số lượng không được âm")
    private Integer quantity = 0;
}
