package com.nexus.evolution.user;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.product.Product;
import com.nexus.evolution.shared.exception.ResourceNotFoundException;
import com.nexus.evolution.user.dto.CreateUserRequest;
import com.nexus.evolution.user.dto.UpdateUserRequest;
import com.nexus.evolution.user.dto.UserResponse;

@Service
public class UserService {
	
    private final UserRepository userRepository;
    
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Transactional
    public Long create(CreateUserRequest dto, Role role) {
        User user = new User();
        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setPassword(dto.password());
        user.setRole(role);
        
        return userRepository.save(user).getId();
    }
    
    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(this::mapToResponse).toList();
    }
    
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
    	User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", id));

        return mapToResponse(user);
    }
    
    @Transactional
    public void update(Long id, UpdateUserRequest dto, Role role) {
        // No Spring Data JPA, o .save() atualiza se o ID já existir no banco
    	User user = userRepository.findById(id)
    			.orElseThrow(() -> new ResourceNotFoundException("Usuário", id));
    	
    	user.setName(dto.name());
    	user.setEmail(dto.email());
    	user.setRole(role);
    }
    
    public void deleteById(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuário", id);
        }
        userRepository.deleteById(id);
    }
    
    private UserResponse mapToResponse(User user) {
    	return new UserResponse(
    			user.getId(),
    			user.getName(),
    			user.getEmail(),
    			user.getRole()
    		);
    }
}