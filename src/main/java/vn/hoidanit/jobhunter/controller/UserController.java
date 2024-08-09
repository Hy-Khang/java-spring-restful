package vn.hoidanit.jobhunter.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import vn.hoidanit.jobhunter.domain.User;
import vn.hoidanit.jobhunter.service.UserService;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/user")
    public List<User> getAllUser() {
        List<User> users = this.userService.fetchAllUsers();
        return users;
    }

    @GetMapping("/user/{id}")
    public User getAllUser(@PathVariable("id") long id) {
        return this.userService.fetchUserById(id);
    }

    @PostMapping("/user")
    public User createNewUser(@RequestBody User user) {
        User newUser = this.userService.handleCreateUser(user);
        return newUser;
    }

    @PutMapping("/user")
    public User updateUser(@RequestBody User user) {
        User existingUser = this.userService.handleCreateUser(user);
        return existingUser;
    }

    @DeleteMapping("/user/{id}")
    public String deleteUser(@PathVariable("id") long id) {
        this.userService.handleDeleteUser(id);
        return "Delete";
    }
}
