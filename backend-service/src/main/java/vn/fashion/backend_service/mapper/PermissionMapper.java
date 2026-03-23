package vn.fashion.backend_service.mapper;

import vn.fashion.backend_service.model.Permission;
import vn.fashion.backend_service.model.request.PermissionRequest;
import vn.fashion.backend_service.model.response.PermissionResponse;

public class PermissionMapper {

    public static Permission toEntity(PermissionRequest req) {
        Permission p = new Permission();
        p.setUrl(req.getUrl());
        p.setDescription(req.getDescription());
        p.setMethod(req.getMethod());
        return p;
    }

    public static PermissionResponse toResponse(Permission p) {
        PermissionResponse res = new PermissionResponse();
        res.setId(p.getId());
        res.setUrl(p.getUrl());
        res.setDescription(p.getDescription());
        res.setMethod(p.getMethod());
        return res;
    }
}
