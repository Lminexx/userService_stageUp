package org.example.userservice.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.userservice.DTO.TokenResponse;
import org.example.userservice.DTO.UserDTO;
import org.example.userservice.DTO.UserRequest;
import org.example.userservice.service.TokenService;
import org.example.userservice.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserService userService;
    private final TokenService tokenService;

    public UserController(UserService userService,
                          TokenService tokenService) {
        this.userService = userService;
        this.tokenService = tokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserDTO> createUser(@RequestBody UserRequest userRequest) {
        log.info("Creating user: {}", userRequest);
        return new ResponseEntity<>(userService.createUser(
                userRequest.getUsername(),
                userRequest.getPassword(),
                userRequest.getEmail(),
                userRequest.getRole()),
                HttpStatus.CREATED);
    }
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> loginUser(@RequestBody UserRequest userRequest) {
        String token = tokenService.generateToken(
                userService.loginUser(userRequest.getUsername(), userRequest.getPassword())
        );
        TokenResponse tokenResponse = new TokenResponse();
        tokenResponse.setToken(token);
        return new ResponseEntity<>(tokenResponse, HttpStatus.OK);
    }
}
