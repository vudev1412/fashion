package vn.fashion.backend_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fashion.backend_service.exception.BadRequestException;
import vn.fashion.backend_service.exception.ResourceNotFoundException;
import vn.fashion.backend_service.mapper.PermissionMapper;
import vn.fashion.backend_service.model.Permission;
import vn.fashion.backend_service.model.request.PermissionRequest;
import vn.fashion.backend_service.model.response.PermissionResponse;
import vn.fashion.backend_service.repository.PermissionRepository;
import vn.fashion.backend_service.service.PermissionService;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;

    @Override
    public PermissionResponse create(PermissionRequest req) {
        if (permissionRepository.existsByUrlAndMethod(req.getUrl(), req.getMethod())) {
            throw new BadRequestException(
                    "Permission với URL '" + req.getUrl() + "' và method '" + req.getMethod() + "' đã tồn tại"
            );
        }
        Permission saved = permissionRepository.save(PermissionMapper.toEntity(req));
        return PermissionMapper.toResponse(saved);
    }

    @Override
    public PermissionResponse getById(Long id) {
        Permission p = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission không tồn tại với id: " + id));
        return PermissionMapper.toResponse(p);
    }

    @Override
    public Page<PermissionResponse> getAll(Pageable pageable) {
        return permissionRepository.findAll(pageable)
                .map(PermissionMapper::toResponse);
    }

    @Override
    public PermissionResponse update(Long id, PermissionRequest req) {
        Permission p = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission không tồn tại với id: " + id));

        boolean urlOrMethodChanged = !p.getUrl().equals(req.getUrl()) || !p.getMethod().equals(req.getMethod());
        if (urlOrMethodChanged && permissionRepository.existsByUrlAndMethod(req.getUrl(), req.getMethod())) {
            throw new BadRequestException(
                    "Permission với URL '" + req.getUrl() + "' và method '" + req.getMethod() + "' đã tồn tại"
            );
        }

        p.setUrl(req.getUrl());
        p.setDescription(req.getDescription());
        p.setMethod(req.getMethod());

        return PermissionMapper.toResponse(permissionRepository.save(p));
    }

    @Override
    public void delete(Long id) {
        if (!permissionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Permission không tồn tại với id: " + id);
        }
        permissionRepository.deleteById(id);
    }
}