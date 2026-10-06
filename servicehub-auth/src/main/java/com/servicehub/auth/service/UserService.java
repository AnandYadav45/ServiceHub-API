package com.servicehub.auth.service;

import com.servicehub.auth.dto.UserDto;
import com.servicehub.auth.dto.UserSaveRequest;
import com.servicehub.auth.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    List<UserDto> fetchUsers();

    UserDto fetchUsersById(Long id);

    UserDto saveOrUpdateUsers(UserSaveRequest userSaveRequest);

    void deleteUserById(Long id);

}
