package com.ngovantai.example909.service.impl;

import com.ngovantai.example909.dto.UserDto;
import com.ngovantai.example909.entity.User;
import com.ngovantai.example909.repository.UserRepository;
import com.ngovantai.example909.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public User createUser(UserDto dto) {
        User user = User.builder()
                .username(dto.getUsername())
                .password(dto.getPassword())
                .fullName(dto.getFullName())
                .role(dto.getRole())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .imageUrl(dto.getImageUrl())
                .isActive(true)
                .build();
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
