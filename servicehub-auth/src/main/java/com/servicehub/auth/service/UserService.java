package com.servicehub.auth.service;

import com.servicehub.auth.dto.UserDto;
import com.servicehub.auth.dto.UserSaveRequest;
import com.servicehub.auth.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UserService {

    Page<UserDto> fetchUsers(Pageable pageable);

    UserDto fetchUsersById(Long id);

    UserDto saveOrUpdateUsers(UserSaveRequest userSaveRequest);

    void deleteUserById(Long id);

}
