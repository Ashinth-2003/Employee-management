
package com.example.employee_management_api.controller;

import com.example.employee_management_api.dto.EncryptedLoginRequest;
import com.example.employee_management_api.dto.LoginRequest;
import com.example.employee_management_api.dto.LoginResponse;
import com.example.employee_management_api.entity.User;
import com.example.employee_management_api.service.AesEncryptionService;
import com.example.employee_management_api.service.AuthService;
import com.example.employee_management_api.service.JwtService;
import tools.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final AesEncryptionService aesService;
    private final ObjectMapper objectMapper;

    public AuthController(
            AuthService authService,
            JwtService jwtService,
            AesEncryptionService aesService,
            ObjectMapper objectMapper) {

        this.authService = authService;
        this.jwtService = jwtService;
        this.aesService = aesService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody EncryptedLoginRequest request) {

        try {
            String decryptedJson = aesService.decrypt(
                    request.getEncryptedData(),
                    request.getIv()
            );

            LoginRequest loginRequest =
                    objectMapper.readValue(
                            decryptedJson,
                            LoginRequest.class
                    );

            User user = authService.authenticate(loginRequest);

            String token = jwtService.generateToken(
                    user.getId(),
                    user.getUsername(),
                    user.getRole()
            );

            return new LoginResponse(token);

        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid login credentials or encrypted payload"
            );
        }
    }
}
