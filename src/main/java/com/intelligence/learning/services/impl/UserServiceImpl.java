package com.intelligence.learning.services.impl;

import com.intelligence.learning.entity.UserEntity;
import com.intelligence.learning.mapper.UserMapper;
import com.intelligence.learning.model.dto.UserDto;
import com.intelligence.learning.model.enums.Role;
import com.intelligence.learning.repository.UserRepository;
import com.intelligence.learning.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;


    @Override
    public UserDto registerUser(UserDto userDto) {
        UserEntity userEntity = userMapper.toEntity(userDto);
        userEntity.setPassword(passwordEncoder.encode(userEntity.getPassword()));
        userEntity.setRole(Role.USER);
        return userMapper.toDTO(userRepository.save(userEntity));
    }

}
