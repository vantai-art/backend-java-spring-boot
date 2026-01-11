package com.ngovantai.example909.service;

import com.ngovantai.example909.dto.UserDto;
import com.ngovantai.example909.entity.User;

import java.util.List;

public interface UserService {
    User createUser(UserDto dto);

    List<User> getAllUsers();

    User getUserById(Long id);
}
