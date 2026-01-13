package com.nexus.evolution.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/{id}")
    @Operation(summary = "Obter usuário por id")
    public Optional<User> getById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar um usuário")
    public User update(@PathVariable Long id, @RequestBody User user) {
        // Garantimos que o ID da URL seja o ID do objeto atualizado
        user.setId(id);
        return userService.update(user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir um usuário")
    public void delete(@PathVariable Long id) {
        userService.deleteById(id);
    }
}