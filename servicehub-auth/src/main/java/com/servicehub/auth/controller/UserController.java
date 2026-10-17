package com.servicehub.auth.controller;

import com.servicehub.auth.dto.UserDto;
import com.servicehub.auth.dto.UserSaveRequest;
import com.servicehub.auth.service.UserService;
import com.servicehub.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<ApiResponse<Page<UserDto>>> getAllUsers(@PageableDefault(
            page = 0, size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(userService.fetchUsers(pageable)));

    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id){
        return ResponseEntity.ok(userService.fetchUsersById(id));
    }


    @PostMapping("/createOrUpdate")
    public UserDto createOrUpdateUser(@Valid @RequestBody UserSaveRequest request){
        return userService.saveOrUpdateUsers(request);

    }
}