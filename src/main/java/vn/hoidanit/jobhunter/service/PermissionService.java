package vn.hoidanit.jobhunter.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import vn.hoidanit.jobhunter.domain.Permission;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.repository.PermissionRepository;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;

    public PermissionService(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;

    }

    public ResultPaginationDTO fetchAllPermissions(Specification<Permission> spec, Pageable pageable) {
        Page<Permission> pagePermission = this.permissionRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();

        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pagePermission.getTotalPages());
        meta.setTotal(pagePermission.getTotalElements());

        rs.setMeta(meta);

        // List<ResPermissionDTO> list = pagePermission.getContent()
        // .stream().map(item -> this.convertToResPermissionDTO(item))
        // .collect(Collectors.toList());

        rs.setResult(pagePermission.getContent());

        return rs;
    }

    public Permission fetchPermissionById(long id) {
        Optional<Permission> permissionOptional = this.permissionRepository.findById(id);
        if (permissionOptional.isPresent()) {
            return permissionOptional.get();
        }
        return null;
    }

    public Permission handleCreatePermission(Permission permission) {
        return this.permissionRepository.save(permission);
    }

    public Permission handleUpdatePermission(Permission permission) {
        // save
        Permission existedPermission = this.fetchPermissionById(permission.getId());
        if (existedPermission != null) {
            existedPermission.setName(permission.getName());
            existedPermission.setApiPath(permission.getApiPath());
            existedPermission.setMethod(permission.getMethod());
            existedPermission.setModule(permission.getModule());
            existedPermission = this.permissionRepository.save(existedPermission);
        }

        return existedPermission;
    }

    public void deletePermission(long id) {
        // delete permission_role
        Optional<Permission> permissionOptional = this.permissionRepository.findById(id);
        if (permissionOptional.isPresent()) {
            Permission currentPermission = permissionOptional.get();
            currentPermission.getRoles().forEach(role -> role.getPermissions().remove(currentPermission));

            // delete permission
            this.permissionRepository.delete(currentPermission);
        }
    }

    public boolean checkPermissionExisted(Permission permission) {
        boolean isExist = permissionRepository.existsByApiPathAndMethodAndModule(
                permission.getApiPath(),
                permission.getMethod(),
                permission.getModule());

        return isExist;
    }

}
