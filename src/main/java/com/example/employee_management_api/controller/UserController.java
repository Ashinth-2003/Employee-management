
package com.example.employee_management_api.controller;

import com.example.employee_management_api.dto.CreateUserRequest;
import com.example.employee_management_api.entity.User;
import com.example.employee_management_api.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String createUser(@RequestBody CreateUserRequest request) {
        System.out.println("========== USER CONTROLLER REACHED ==========");
        System.out.println("Creating username: " + request.getUsername());
        System.out.println("Employee ID: " + request.getEmployeeId());

        User user = userService.createUser(request);

        return "User created successfully. Username: " + user.getUsername();
    }
}
