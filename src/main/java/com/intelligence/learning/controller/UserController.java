package com.intelligence.learning.controller;


import com.intelligence.learning.model.dto.UserDto;
import com.intelligence.learning.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@AllArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
//    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<UserDto> registerUser(@RequestBody  UserDto userDto){
//        return new ResponseEntity<>(userService.registerUser(userDto), HttpStatus.CREATED);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.registerUser(userDto));
//        return userService.registerUser(userDto);
    }


}
