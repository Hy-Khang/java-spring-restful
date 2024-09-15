package vn.hoidanit.jobhunter.controller;

import java.security.Permission;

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
import vn.hoidanit.jobhunter.domain.Role;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.service.PermissionService;
import vn.hoidanit.jobhunter.service.RoleService;
import vn.hoidanit.jobhunter.util.annotation.ApiMessage;
import vn.hoidanit.jobhunter.util.error.IdInvalidException;

@RestController
@RequestMapping("/api/v1")
public class RoleController {

    private final RoleService roleService;
    private final PermissionService permissionService;

    public RoleController(RoleService roleService, PermissionService permissionService) {
        this.roleService = roleService;
        this.permissionService = permissionService;
    }

    @GetMapping("/roles")
    @ApiMessage("Fetch all roles")
    public ResponseEntity<ResultPaginationDTO> getAllRoles(
            @Filter Specification<Role> spec,
            Pageable pageable) {

        ResultPaginationDTO roles = this.roleService.fetchAllRoles(spec, pageable);

        return ResponseEntity.ok(roles);
    }

    @GetMapping("/roles/{id}")
    @ApiMessage("Fetch a role")
    public ResponseEntity<Role> getRole(@PathVariable("id") long id) throws IdInvalidException {
        Role existedRole = this.roleService.fetchRoleById(id);
        if (existedRole == null) {
            throw new IdInvalidException("Role không tồn tại");
        }

        // ResRoleDTO res =
        // this.roleService.convertToResRoleDTO(existedRole);

        return ResponseEntity.ok(existedRole);
    }

    @PostMapping("/roles")
    @ApiMessage("Create a role")
    public ResponseEntity<Role> createRole(@Valid @RequestBody Role role)
            throws IdInvalidException {
        boolean isRoleExist = this.roleService.checkRoleExisted(role);
        if (isRoleExist) {
            throw new IdInvalidException("Role với name " + role.getName() + " đã tồn tại.");
        }

        Role newRole = this.roleService.handleCreateRole(role);

        return ResponseEntity.status(HttpStatus.CREATED).body(newRole);
    }

    @PutMapping("/roles")
    @ApiMessage("Update a role")
    public ResponseEntity<Role> updateRole(@RequestBody Role role)
            throws IdInvalidException {
        Role currentRole = this.roleService.fetchRoleById(role.getId());
        if (currentRole == null) {
            throw new IdInvalidException("Role với id " + role.getId() + " không tồn tại");
        }

        if (!currentRole.getName().equalsIgnoreCase(role.getName())) {
            boolean isRoleExist = this.roleService.checkRoleExisted(role);
            if (isRoleExist) {
                throw new IdInvalidException("Role với name " + role.getName() + " đã tồn tại.");
            }
        }

        currentRole = this.roleService.handleUpdateRole(role);

        return ResponseEntity.ok(currentRole);
    }

    @DeleteMapping("/roles/{id}")
    @ApiMessage("Delete a role")
    public ResponseEntity<Void> deleteHelloWorld(@PathVariable("id") long id) throws IdInvalidException {
        Role existedRole = this.roleService.fetchRoleById(id);
        if (existedRole == null) {
            throw new IdInvalidException("Role không tồn tại");
        }
        this.roleService.deleteRole(id);
        return ResponseEntity.ok(null);
    }
}
