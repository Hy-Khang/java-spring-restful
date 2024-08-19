package vn.hoidanit.jobhunter.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import vn.hoidanit.jobhunter.domain.User;
import vn.hoidanit.jobhunter.domain.dto.Meta;
import vn.hoidanit.jobhunter.domain.dto.ResCreateUserDTO;
import vn.hoidanit.jobhunter.domain.dto.ResFetchUsersDTO;
import vn.hoidanit.jobhunter.domain.dto.ResUpdateUserDTO;
import vn.hoidanit.jobhunter.domain.dto.ResultPaginationDTO;
import vn.hoidanit.jobhunter.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // public List<User> fetchAllUsers(Pageable pageable) {
    // Page<User> pageUser = this.userRepository.findAll(pageable);
    // return pageUser.getContent();
    // }

    public ResultPaginationDTO fetchAllUsers(Specification<User> spec, Pageable pageable) {
        Page<User> pageUser = this.userRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        Meta meta = new Meta();

        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());

        meta.setPages(pageUser.getTotalPages());
        meta.setTotal(pageUser.getTotalElements());

        rs.setMeta(meta);

        List<User> lUsers = pageUser.getContent();
        List<ResFetchUsersDTO> convertUsers = new ArrayList<>();
        for (User user : lUsers) {
            ResFetchUsersDTO convertUser = this.handleConvertUserToResFetchUsersDTO(user);
            convertUsers.add(convertUser);
        }

        rs.setResult(convertUsers);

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
        boolean existingUser = this.userRepository.existsByEmail(user.getEmail());
        if (!existingUser) {
            return this.userRepository.save(user);
        }
        return null;
    }

    public User handleUpdateUser(User reqUser) {
        User existingUser = this.fetchUserById(reqUser.getId());

        if (existingUser != null) {
            existingUser.setEmail(reqUser.getEmail());
            existingUser.setName(reqUser.getName());
            existingUser.setAge(reqUser.getAge());
            existingUser.setGender(reqUser.getGender());
            existingUser.setAddress(reqUser.getAddress());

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

    public ResCreateUserDTO handleConvertUserToResCreateUserDTO(User user) {
        ResCreateUserDTO res = new ResCreateUserDTO();

        res.setId(user.getId());
        res.setEmail(user.getEmail());
        res.setName(user.getName());
        res.setAge(user.getAge());
        res.setGender(user.getGender());
        res.setAddress(user.getAddress());
        res.setCreatedAt(user.getCreatedAt());

        return res;
    }

    public ResUpdateUserDTO handleConvertUserToResUpdateUserDTO(User user) {
        ResUpdateUserDTO res = new ResUpdateUserDTO();

        res.setId(user.getId());
        res.setEmail(user.getEmail());
        res.setName(user.getName());
        res.setAge(user.getAge());
        res.setGender(user.getGender());
        res.setAddress(user.getAddress());
        res.setUpdatedAt(user.getUpdatedAt());

        return res;
    }

    public ResFetchUsersDTO handleConvertUserToResFetchUsersDTO(User user) {
        ResFetchUsersDTO res = new ResFetchUsersDTO();

        res.setId(user.getId());
        res.setEmail(user.getEmail());
        res.setName(user.getName());
        res.setAge(user.getAge());
        res.setGender(user.getGender());
        res.setAddress(user.getAddress());
        res.setCreatedAt(user.getCreatedAt());
        res.setUpdatedAt(user.getUpdatedAt());

        return res;
    }

}
