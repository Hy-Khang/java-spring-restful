package vn.hoidanit.jobhunter.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import vn.hoidanit.jobhunter.domain.Permission;
import vn.hoidanit.jobhunter.domain.Role;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.repository.PermissionRepository;
import vn.hoidanit.jobhunter.repository.RoleRepository;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RoleService(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    public ResultPaginationDTO fetchAllRoles(Specification<Role> spec, Pageable pageable) {
        Page<Role> pageRole = this.roleRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();

        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageRole.getTotalPages());
        meta.setTotal(pageRole.getTotalElements());

        rs.setMeta(meta);

        // List<ResRoleDTO> list = pageRole.getContent()
        // .stream().map(item -> this.convertToResRoleDTO(item))
        // .collect(Collectors.toList());

        rs.setResult(pageRole.getContent());

        return rs;
    }

    public Role fetchRoleById(long id) {
        Optional<Role> roleOptional = this.roleRepository.findById(id);
        if (roleOptional.isPresent()) {
            return roleOptional.get();
        }
        return null;
    }

    public Role handleCreateRole(Role role) {
        if (role.getPermissions() != null) {
            List<Long> reqIds = role.getPermissions()
                    .stream().map(item -> item.getId())
                    .collect(Collectors.toList());

            List<Permission> dbPermissions = this.permissionRepository.findByIdIn(reqIds);
            role.setPermissions(dbPermissions);
        }

        return this.roleRepository.save(role);
    }

    public Role handleUpdateRole(Role role) {
        // check permission
        if (role.getPermissions() != null) {
            List<Long> reqIds = role.getPermissions()
                    .stream().map(item -> item.getId())
                    .collect(Collectors.toList());

            List<Permission> dbPermissions = this.permissionRepository.findByIdIn(reqIds);
            role.setPermissions(dbPermissions);
        }

        // save
        Role roleDB = this.fetchRoleById(role.getId());
        if (roleDB != null) {
            roleDB.setName(role.getName());
            roleDB.setDescription(role.getDescription());
            roleDB.setActive(role.isActive());
            roleDB.setPermissions(role.getPermissions());

            roleDB = this.roleRepository.save(roleDB);
        }

        return roleDB;
    }

    public void deleteRole(long id) {
        this.roleRepository.deleteById(id);
    }

    public boolean checkRoleExisted(Role role) {
        return roleRepository.existsByName(role.getName());
    }

}
