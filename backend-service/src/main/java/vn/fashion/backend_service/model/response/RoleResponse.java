package vn.fashion.backend_service.model.response;

import lombok.*;
import vn.fashion.backend_service.common.HttpMethodEnum;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleResponse {
    private Long id;
    private String name;
    private String description;
    private List<PermissionInfo> permissions;

    @Getter
    @Setter
    public static class PermissionInfo {
        private Long id;
        private String url;
        private String description;
        private HttpMethodEnum method;
    }
}
