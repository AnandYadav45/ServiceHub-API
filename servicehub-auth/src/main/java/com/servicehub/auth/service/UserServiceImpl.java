package com.servicehub.auth.service;

import com.servicehub.auth.dto.UserDto;
import com.servicehub.auth.dto.UserSaveRequest;
import com.servicehub.auth.entity.User;
import com.servicehub.auth.mapper.UserMapper;
import com.servicehub.auth.repository.UserRepository;
import com.servicehub.common.dto.ApiError;
import com.servicehub.common.exception.FieldConflictException;
import com.servicehub.common.exception.ResourceNotFoundException;
import com.servicehub.common.exception.ServiceHubException;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }


    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> fetchUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return users.map(userMapper::toUser);

    }

    @Override
    @Transactional(readOnly = true)
    public UserDto fetchUsersById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found with id "+ id)
                );

        return userMapper.toUser(user);
    }

    @Override
    @Transactional
    public UserDto saveOrUpdateUsers(UserSaveRequest request) {
        User user;
        // Create New USER


        if(request.id() == null){
            // First Validating the unique constraint
            userRepository.findByEmail(request.email())
                    .ifPresent( existingUser -> {
                        throw new FieldConflictException(
                                "AUTH-409-002",
                                "Email address already exists",
                                List.of(
                                        new ApiError.FieldError(
                                                "Email Address",
                                                "Email address already exists"
                                        )
                                )
                        );
                    });

            userRepository.findByPhoneNumber(request.phoneNumber())
                    .ifPresent(existingUser ->{
                        throw new FieldConflictException(
                                "AUTH-409-001",
                                "Phone number already exists",
                                List.of(
                                        new ApiError.FieldError(
                                                "phoneNumber",
                                                "Phone number already exists"
                                        )
                                )
                        );
                    });
            if(request.password() == null || request.password().isBlank()){
               throw new ServiceHubException(
                       HttpStatus.BAD_REQUEST,
                       "PASSWORD_REQUIRED",
                       "Password is required when creating a user"
               );
            }
            user = userMapper.toEntity(request);

            user.setPassword(passwordEncoder.encode(request.password()));
            user.setActive(false);

        }

        // Update  the existing user
        else {
            user = userRepository.findById(request.id())
                    .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found with id "+ request.id()
                    ));

            userMapper.updateEntityFromRequest(request, user);
            if(request.password() != null && !request.password().isBlank()){
                user.setPassword(passwordEncoder.encode(request.password()));
            }
            user.setActive(request.isActive());
        }

        User savedUser = userRepository.save(user);
        return userMapper.toUser(savedUser);
    }

    @Override
    @Transactional
    public void deleteUserById(Long id) {

    }
}
