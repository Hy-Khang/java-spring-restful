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
import vn.hoidanit.jobhunter.domain.Job;
import vn.hoidanit.jobhunter.domain.User;
import vn.hoidanit.jobhunter.domain.response.ResCreateUserDTO;
import vn.hoidanit.jobhunter.domain.response.ResUpdateUserDTO;
import vn.hoidanit.jobhunter.domain.response.ResUserDTO;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.service.UserService;
import vn.hoidanit.jobhunter.util.annotation.ApiMessage;
import vn.hoidanit.jobhunter.util.error.IdInvalidException;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    @ApiMessage("Fetch all users")
    public ResponseEntity<ResultPaginationDTO> fetchAllUsers(
            @Filter Specification<User> spec,
            Pageable pageable) {

        ResultPaginationDTO users = this.userService.fetchAllUsers(spec, pageable);

        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    @ApiMessage("Fetch user by id")
    public ResponseEntity<ResUserDTO> fetchUser(@PathVariable("id") long id) throws IdInvalidException {
        // User existingUser = this.userService.fetchUserById(id);
        boolean isIdExisted = this.userService.isIdExisted(id);

        if (!isIdExisted) {
            throw new IdInvalidException("User có Id " + id + " không tồn tại. Vui lòng nhập id khác!");
        }

        User existingUser = this.userService.fetchUserById(id);

        ResUserDTO res = this.userService.convertToResUserDTO(existingUser);

        return ResponseEntity.ok(res);
    }

    @PostMapping("/users")
    @ApiMessage("Create a new user")
    public ResponseEntity<ResCreateUserDTO> createNewUser(@Valid @RequestBody User user) throws IdInvalidException {
        boolean isEmailExisted = this.userService.isEmailExisted(user.getEmail());

        if (isEmailExisted) {
            throw new IdInvalidException("Email " + user.getEmail() + " đã tồn tại. Vui lòng nhập email khác!");
        }

        User newUser = this.userService.handleCreateUser(user);

        ResCreateUserDTO res = this.userService.convertToResCreateUserDTO(newUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PutMapping("/users")
    @ApiMessage("Update a user")
    public ResponseEntity<ResUpdateUserDTO> updateUser(@Valid @RequestBody User user) throws IdInvalidException {
        User existingUser = this.userService.handleUpdateUser(user);

        if (existingUser == null) {
            throw new IdInvalidException("User có Id " + user.getId() + " không tồn tại. Vui lòng nhập id khác!");
        }

        ResUpdateUserDTO res = this.userService.convertToResUpdateUserDTO(existingUser);

        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/users/{id}")
    @ApiMessage("Delete a user")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") long id) throws IdInvalidException {
        User existingUser = this.userService.fetchUserById(id);

        if (existingUser == null) {
            throw new IdInvalidException("User có Id " + id + " không tồn tại. Vui lòng nhập id khác!");
        }

        this.userService.handleDeleteUser(id);
        return ResponseEntity.ok(null);
    }

    @GetMapping("/users/by-company")
    public ResponseEntity<ResultPaginationDTO> fetchAllJobsByUserCompany(
            @Filter Specification<User> spec,
            Pageable pageable) {

        ResultPaginationDTO users = this.userService.fetchUsersByCompany(spec, pageable);

        return ResponseEntity.ok(users);
    }
}
