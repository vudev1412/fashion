package vn.fashion.backend_service.model.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItemRequest {

    @NotNull(message = "Variant không được để trống")
    private Long productVariantId;

    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    private Integer quantity = 1;
}