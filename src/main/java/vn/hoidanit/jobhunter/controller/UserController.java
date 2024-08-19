package vn.hoidanit.jobhunter.controller;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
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
import vn.hoidanit.jobhunter.domain.User;
import vn.hoidanit.jobhunter.domain.dto.ResultPaginationDTO;
import vn.hoidanit.jobhunter.domain.dto.ResCreateUserDTO;
import vn.hoidanit.jobhunter.domain.dto.ResFetchUsersDTO;
import vn.hoidanit.jobhunter.domain.dto.ResUpdateUserDTO;
import vn.hoidanit.jobhunter.service.UserService;
import vn.hoidanit.jobhunter.util.annotation.ApiMessage;
import vn.hoidanit.jobhunter.util.error.IdInvalidException;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/users")
    @ApiMessage("Fetch all users")
    public ResponseEntity<ResultPaginationDTO> getAllUser(
            @Filter Specification<User> spec,
            Pageable pageable) {

        ResultPaginationDTO users = this.userService.fetchAllUsers(spec, pageable);

        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    @ApiMessage("Fetch user by id")
    public ResponseEntity<ResFetchUsersDTO> getAllUser(@PathVariable("id") long id) throws IdInvalidException {
        User existingUser = this.userService.fetchUserById(id);

        if (existingUser == null) {
            throw new IdInvalidException("User có Id " + id + " không tồn tại. Vui lòng nhập id khác!");
        }

        User currentUser = this.userService.fetchUserById(id);

        ResFetchUsersDTO res = this.userService.handleConvertUserToResFetchUsersDTO(currentUser);

        return ResponseEntity.ok(res);
    }

    @PostMapping("/users")
    @ApiMessage("Create a new user")
    public ResponseEntity<ResCreateUserDTO> createNewUser(@Valid @RequestBody User user) throws IdInvalidException {
        boolean isEmailExisted = this.userService.isEmailExisted(user.getEmail());

        if (isEmailExisted) {
            throw new IdInvalidException("Email " + user.getEmail() + " đã tồn tại. Vui lòng nhập email khác!");
        }

        String hashPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashPassword);
        User newUser = this.userService.handleCreateUser(user);

        ResCreateUserDTO res = this.userService.handleConvertUserToResCreateUserDTO(newUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PutMapping("/users")
    @ApiMessage("Update a user")
    public ResponseEntity<ResUpdateUserDTO> updateUser(@Valid @RequestBody User user) throws IdInvalidException {
        User existingUser = this.userService.fetchUserById(user.getId());

        if (existingUser == null) {
            throw new IdInvalidException("User có Id " + user.getId() + " không tồn tại. Vui lòng nhập id khác!");
        }

        existingUser = this.userService.handleUpdateUser(user);

        ResUpdateUserDTO res = this.userService.handleConvertUserToResUpdateUserDTO(existingUser);

        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/users/{id}")
    @ApiMessage("Delete a user")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") long id) throws IdInvalidException {
        User existingUser = this.userService.fetchUserById(id);

        if (existingUser == null) {
            throw new IdInvalidException("User có Id " + id + " không tồn tại. Vui lòng nhập id khác!");
        }

        if (id >= 1500) {
            throw new IdInvalidException("Id khong lon hon 1500");
        }

        this.userService.handleDeleteUser(id);
        return ResponseEntity.ok(null);
    }

}
