package vn.fashion.backend_service.model.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class AddressRequest {
    @NotBlank(message = "Tên người nhận không được để trống")
    private String receiverName;

    @Pattern(regexp = "^[0-9]{10}$", message = "SĐT phải 10 số")
    private String receiverPhone;

    @NotBlank(message = "Tỉnh không được để trống")
    private String province;

    @NotBlank(message = "Quận không được để trống")
    private String district;

    @NotBlank(message = "Phường không được để trống")
    private String ward;

    @NotBlank(message = "Địa chỉ không được để trống")
    private String streetAddress;

    private Boolean isDefault;
}
