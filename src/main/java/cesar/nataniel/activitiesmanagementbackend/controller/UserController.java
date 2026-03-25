package cesar.nataniel.activitiesmanagementbackend.controller;


import cesar.nataniel.activitiesmanagementbackend.dto.RequestUserDTO;
import cesar.nataniel.activitiesmanagementbackend.mapper.UserMapper;
import cesar.nataniel.activitiesmanagementbackend.model.User;
import cesar.nataniel.activitiesmanagementbackend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @Autowired
    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    // Endpoint to get all users
    @GetMapping
    public List<User> getAll() {
        return userService.getAll();
    }

    // Endpoint to create a user
    @PostMapping
    public User createUser(@Valid @RequestBody RequestUserDTO requestUserDTO) {
        return userService.createUser(this.userMapper.toEntity(requestUserDTO));
    }

    @GetMapping("/getUsers")
    public List<String> getUsers() {
        return userService.getUsers();
    }
}
