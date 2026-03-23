package vn.fashion.backend_service.model.response;

import lombok.Getter;
import lombok.Setter;
import vn.fashion.backend_service.common.HttpMethodEnum;

@Getter
@Setter
public class PermissionResponse {
    private Long id;
    private String url;
    private String description;
    private HttpMethodEnum method;
}
