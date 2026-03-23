package vn.fashion.backend_service.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import vn.fashion.backend_service.common.HttpMethodEnum;

@Getter
@Setter
public class PermissionRequest {

    @NotBlank(message = "URL không được để trống")
    private String url;

    private String description;

    @NotNull(message = "Method không được để trống")
    private HttpMethodEnum method;
}
