package vn.fashion.backend_service.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RoleRequest {

    @NotBlank(message = "Tên role không được để trống")
    private String name;

    private String description;

    private List<Long> permissionIds = new ArrayList<>();
}
