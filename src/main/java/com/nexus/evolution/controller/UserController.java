package com.nexus.evolution.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.evolution.entity.User;
import com.nexus.evolution.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/users")
@Tag(name = "Usuários", description = "Endpoint para gerenciar usuários")
public class UserController {
	private final UserService userService;
	
	public UserController(UserService userService) {
    	this.userService = userService;
    }
	
	@PostMapping
    @ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Cria um novo usuário")
    public User create(@RequestBody User user) {
        return userService.create(user);
    }

    @GetMapping
    @Operation(summary = "Lista todos os usuários")
    public List<User> list() {
        return userService.findAll();
    }    
}
