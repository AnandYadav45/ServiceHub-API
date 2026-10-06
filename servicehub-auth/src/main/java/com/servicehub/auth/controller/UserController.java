package com.servicehub.auth.controller;

import com.servicehub.auth.dto.UserDto;
import com.servicehub.auth.dto.UserSaveRequest;
import com.servicehub.auth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserDto> getAllUsers() {
        return userService.fetchUsers();

    }

    @GetMapping("/{id}")
    public UserDto getUserById(@PathVariable Long id){
        return userService.fetchUsersById(id);
    }


    @PostMapping("/createOrUpdate")
    public UserDto createOrUpdateUser(@Valid @RequestBody UserSaveRequest request){
        return userService.saveOrUpdateUsers(request);

    }
}