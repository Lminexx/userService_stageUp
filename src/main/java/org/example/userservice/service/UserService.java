package org.example.userservice.service;

import lombok.extern.slf4j.Slf4j;
import org.example.userservice.DTO.UserDTO;
import org.example.userservice.entity.Role;
import org.example.userservice.entity.User;
import org.example.userservice.mapping.UserMapper;
import org.example.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
@Slf4j
@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository,
                       UserMapper userMapper,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDTO createUser(String username, String password, String email, String role){
        if(userRepository.existsByUsername(username)){
            throw new RuntimeException("Username is already in use");
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword_hash(passwordEncoder.encode(password));
        user.setRole(Role.valueOf(role));
        userRepository.save(user);
        return userMapper.toUserDTO(user);
    }

    public User  loginUser(String username, String password){

        log.info("login username : {}", username);

        User user = userRepository.getUserByUsername(username).orElseThrow(()->
                new RuntimeException("User not found"));

        if(!passwordEncoder.matches(password, user.getPassword_hash())){
            throw new RuntimeException("Incorrect password");
        }

        return user;
    }

    public User getUserById(Long id){
        return userRepository.findById(id).orElseThrow();
    }

}
