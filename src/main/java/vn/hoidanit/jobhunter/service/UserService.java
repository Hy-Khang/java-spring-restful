package vn.hoidanit.jobhunter.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.turkraft.springfilter.builder.FilterBuilder;
import com.turkraft.springfilter.converter.FilterSpecificationConverter;

import vn.hoidanit.jobhunter.domain.Company;
import vn.hoidanit.jobhunter.domain.Role;
import vn.hoidanit.jobhunter.domain.User;
import vn.hoidanit.jobhunter.domain.response.ResCreateUserDTO;
import vn.hoidanit.jobhunter.domain.response.ResUpdateUserDTO;
import vn.hoidanit.jobhunter.domain.response.ResUserDTO;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.repository.UserRepository;
import vn.hoidanit.jobhunter.util.SecurityUtil;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CompanyService companyService;
    private final RoleService roleService;

    private final FilterBuilder filterBuilder;
    private final FilterSpecificationConverter filterSpecificationConverter;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, CompanyService companyService,
            RoleService roleService, FilterBuilder filterBuilder,
            FilterSpecificationConverter filterSpecificationConverter) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.companyService = companyService;
        this.roleService = roleService;
        this.filterBuilder = filterBuilder;
        this.filterSpecificationConverter = filterSpecificationConverter;
    }

    // public List<User> fetchAllUsers(Pageable pageable) {
    // Page<User> pageUser = this.userRepository.findAll(pageable);
    // return pageUser.getContent();
    // }

    public ResultPaginationDTO fetchAllUsers(Specification<User> spec, Pageable pageable) {
        Page<User> pageUser = this.userRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();

        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageUser.getTotalPages());
        meta.setTotal(pageUser.getTotalElements());

        rs.setMeta(meta);

        // List<User> lUsers = pageUser.getContent();
        // List<ResUserDTO> convertUsers = new ArrayList<>();
        // for (User user : lUsers) {
        // ResUserDTO convertUser = this.convertToResUserDTO(user);
        // convertUsers.add(convertUser);
        // }

        // remove sensitive data
        List<ResUserDTO> listUser = pageUser.getContent()
                .stream().map(item -> this.convertToResUserDTO(item))
                .collect(Collectors.toList());

        rs.setResult(listUser);

        return rs;
    }

    public User fetchUserById(long id) {
        Optional<User> userOptional = this.userRepository.findById(id);
        if (userOptional.isPresent()) {
            return userOptional.get();
        }
        return null;
    }

    public User handleCreateUser(User user) {
        // hash password
        String hashPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashPassword);

        // check company
        if (user.getCompany() != null) {
            Company company = this.companyService.fetchCompanyById(user.getCompany().getId());
            user.setCompany(company);
        }

        // check role
        if (user.getRole() != null) {
            Role role = this.roleService.fetchRoleById(user.getRole().getId());
            user.setRole(role);
        }

        return this.userRepository.save(user);
    }

    public User handleUpdateUser(User reqUser) {
        User existingUser = this.fetchUserById(reqUser.getId());

        if (existingUser != null) {
            existingUser.setName(reqUser.getName());
            existingUser.setAge(reqUser.getAge());
            existingUser.setGender(reqUser.getGender());
            existingUser.setAddress(reqUser.getAddress());

            // check company
            if (reqUser.getCompany() != null) {
                Company company = this.companyService.fetchCompanyById(reqUser.getCompany().getId());
                existingUser.setCompany(company);
            }

            // check role
            if (reqUser.getRole() != null) {
                Role role = this.roleService.fetchRoleById(reqUser.getRole().getId());
                reqUser.setRole(role);
            }

            existingUser = this.userRepository.save(existingUser);
        }

        return existingUser;
    }

    public void handleDeleteUser(long id) {
        this.userRepository.deleteById(id);
    }

    public User handleGetUserByUsername(String username) {
        return this.userRepository.findByEmail(username);
    }

    public boolean isEmailExisted(String email) {
        return this.userRepository.existsByEmail(email);
    }

    public boolean isIdExisted(long id) {
        return this.userRepository.existsById(id);
    }

    public ResCreateUserDTO convertToResCreateUserDTO(User user) {
        ResCreateUserDTO res = new ResCreateUserDTO();
        ResCreateUserDTO.CompanyUser resCompany = new ResCreateUserDTO.CompanyUser();

        res.setId(user.getId());
        res.setEmail(user.getEmail());
        res.setName(user.getName());
        res.setAge(user.getAge());
        res.setGender(user.getGender());
        res.setAddress(user.getAddress());
        res.setCreatedAt(user.getCreatedAt());

        if (user.getCompany() != null) {
            resCompany.setId(user.getCompany().getId());
            resCompany.setName(user.getCompany().getName());
            res.setCompany(resCompany);
        }

        return res;
    }

    public ResUpdateUserDTO convertToResUpdateUserDTO(User user) {
        ResUpdateUserDTO res = new ResUpdateUserDTO();
        ResUpdateUserDTO.CompanyUser resCompany = new ResUpdateUserDTO.CompanyUser();

        res.setId(user.getId());
        res.setEmail(user.getEmail());
        res.setName(user.getName());
        res.setAge(user.getAge());
        res.setGender(user.getGender());
        res.setAddress(user.getAddress());
        res.setUpdatedAt(user.getUpdatedAt());

        if (user.getCompany() != null) {
            resCompany.setId(user.getCompany().getId());
            resCompany.setName(user.getCompany().getName());
            res.setCompany(resCompany);
        }

        return res;
    }

    public ResUserDTO convertToResUserDTO(User user) {
        ResUserDTO res = new ResUserDTO();
        ResUserDTO.CompanyUser resCompany = new ResUserDTO.CompanyUser();
        ResUserDTO.RoleUser resRole = new ResUserDTO.RoleUser();

        res.setId(user.getId());
        res.setEmail(user.getEmail());
        res.setName(user.getName());
        res.setAge(user.getAge());
        res.setGender(user.getGender());
        res.setAddress(user.getAddress());
        res.setCreatedAt(user.getCreatedAt());
        res.setUpdatedAt(user.getUpdatedAt());

        if (user.getCompany() != null) {
            resCompany.setId(user.getCompany().getId());
            resCompany.setName(user.getCompany().getName());
            res.setCompany(resCompany);
        }

        if (user.getRole() != null) {
            resRole.setId(user.getRole().getId());
            resRole.setName(user.getRole().getName());
            res.setRole(resRole);
        }

        return res;
    }

    public void updateUserToken(String token, String email) {
        User currentUser = this.handleGetUserByUsername(email);
        if (currentUser != null) {
            currentUser.setRefreshToken(token);
            this.userRepository.save(currentUser);
        }
    }

    public User getUserByRefreshTokenAndEmail(String token, String email) {
        return this.userRepository.findByRefreshTokenAndEmail(token, email);
    }

    public ResultPaginationDTO fetchUsersByCompany(
            Specification<User> spec,
            Pageable pageable) {
        Long companyId = null;
        String email = SecurityUtil.getCurrentUserLogin().isPresent() == true
                ? SecurityUtil.getCurrentUserLogin().get()
                : "";
        User currentUser = this.userRepository.findByEmail(email);
        if (currentUser != null) {
            Company userCompany = currentUser.getCompany();
            if (userCompany != null) {
                companyId = userCompany.getId();
            }
        }

        Specification<User> companyInSpec = filterSpecificationConverter.convert(filterBuilder.field("company")
                .in(filterBuilder.input(companyId)).get());

        Specification<User> finalSpec = companyInSpec.and(spec);
        ResultPaginationDTO users = this.fetchAllUsers(finalSpec, pageable);

        return users;
    }
}
