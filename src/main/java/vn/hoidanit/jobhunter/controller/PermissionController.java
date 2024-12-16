package vn.hoidanit.jobhunter.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.turkraft.springfilter.boot.Filter;

import jakarta.validation.Valid;
import vn.hoidanit.jobhunter.domain.Permission;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.service.PermissionService;
import vn.hoidanit.jobhunter.util.annotation.ApiMessage;
import vn.hoidanit.jobhunter.util.error.IdInvalidException;

@RestController
@RequestMapping("/api/v1")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping("/permissions")
    @ApiMessage("Fetch all permissions")
    public ResponseEntity<ResultPaginationDTO> getAllPermissions(
            @Filter Specification<Permission> spec,
            Pageable pageable) {

        ResultPaginationDTO permissions = this.permissionService.fetchAllPermissions(spec, pageable);

        return ResponseEntity.ok(permissions);
    }

    @GetMapping("/permissions/{id}")
    @ApiMessage("Fetch a permission")
    public ResponseEntity<Permission> getPermission(@PathVariable("id") long id) throws IdInvalidException {
        Permission existedPermission = this.permissionService.fetchPermissionById(id);
        if (existedPermission == null) {
            throw new IdInvalidException("Permission không tồn tại");
        }

        // ResPermissionDTO res =
        // this.permissionService.convertToResPermissionDTO(existedPermission);

        return ResponseEntity.ok(existedPermission);
    }

    @PostMapping("/permissions")
    @ApiMessage("Create a permission")
    public ResponseEntity<Permission> createPermission(@Valid @RequestBody Permission permission)
            throws IdInvalidException {
        boolean isExist = this.permissionService.checkPermissionExisted(permission);
        if (isExist) {
            throw new IdInvalidException("Permission đã tồn tại");
        }

        Permission newPermission = this.permissionService.handleCreatePermission(permission);

        return ResponseEntity.status(HttpStatus.CREATED).body(newPermission);
    }

    @PutMapping("/permissions")
    @ApiMessage("Update a permission")
    public ResponseEntity<Permission> updatePermission(@RequestBody Permission permission)
            throws IdInvalidException {
        Permission currentPermission = this.permissionService.fetchPermissionById(permission.getId());
        if (currentPermission == null) {
            throw new IdInvalidException("Permission không tồn tại");
        }

        // check exist by module, apiPath and method
        boolean isExist = this.permissionService.checkPermissionExisted(permission);
        if (isExist) {
            if (currentPermission.getName().equals(permission.getName())) {
                throw new IdInvalidException("Permission đã tồn tại");
            }
        }

        currentPermission = this.permissionService.handleUpdatePermission(permission);

        return ResponseEntity.ok(currentPermission);
    }

    @DeleteMapping("/permissions/{id}")
    @ApiMessage("Delete a permission")
    public ResponseEntity<Void> deletePermission(@PathVariable("id") long id) throws IdInvalidException {
        Permission existedPermission = this.permissionService.fetchPermissionById(id);
        if (existedPermission == null) {
            throw new IdInvalidException("Permission không tồn tại");
        }
        this.permissionService.deletePermission(id);
        return ResponseEntity.ok(null);
    }
}
