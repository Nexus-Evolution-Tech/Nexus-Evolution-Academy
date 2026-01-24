package com.nexus.evolution.user;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.evolution.user.dto.CreateUserRequest;
import com.nexus.evolution.user.dto.UpdateUserRequest;
import com.nexus.evolution.user.dto.UserResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("api/v1/users")
@Tag(name = "Usuários", description = "Endpoint para gerenciar usuários")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @PostMapping("/role/{role}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um novo usuário")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> create(
            @Parameter(description = "Tipo do usuário", schema = @Schema(implementation = Role.class))
            @PathVariable("role") Role role,
            @RequestBody CreateUserRequest dtoBody // se quiser receber mais campos no body
    ) {
        // se preferir, sobrescreve dtoBody.type() com o path var 'type' antes de criar
        Long id = userService.create(dtoBody, role);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }

    @GetMapping
    @Operation(summary = "Lista todos os usuários")
    public ResponseEntity<List<UserResponse>> list() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter usuário por id")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }
    
    @PatchMapping("/{id}/role/{role}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Atualizar um usuário")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateType(
            @PathVariable Long id,
            @Parameter(description = "Novo tipo do usuário", schema = @Schema(implementation = Role.class))
            @PathVariable("role") Role role,
            @RequestBody UpdateUserRequest dtoBody
    ) {
        userService.update(id, dtoBody, role);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir um usuário")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
