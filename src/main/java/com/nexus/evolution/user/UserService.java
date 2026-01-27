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
    private final PasswordEncoder passwordEncoder;
    
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Transactional
    public void promoteToAdmin(Long id) {
        User user = findUser(id);
        
        if (user.getRole() == Role.ADMIN) {
            return; // já é admin, não faz nada
        }

        user.setRole(Role.ADMIN);
    }
    
    @Transactional
    public void unpromoteToStudent(Long id) {
        User user = findUser(id);
        
        if (user.getRole() == Role.STUDENT) {
            return; // já é student, não faz nada
        }

        user.setRole(Role.STUDENT);
    }
    
    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAllByActiveTrue().stream().map(this::mapToResponse).toList();
    }
    
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
    	User user = findUser(id);

        return mapToResponse(user);
    }
    
    @Transactional
    public void update(Long id, UpdateUserRequest dto) {
        // No Spring Data JPA, o .save() atualiza se o ID já existir no banco
    	User user = findUser(id);
    	
    	user.setName(dto.name());
    	user.setEmail(dto.email());
    }
    
    @Transactional
    public void deleteById(Long id) {
        User user = findUser(id);

        if (Boolean.FALSE.equals(user.getActive())) {
            return;
        }

        user.setActive(false);
    }
    
    private UserResponse mapToResponse(User user) {
    	return new UserResponse(
    			user.getId(),
    			user.getName(),
    			user.getEmail(),
    			user.getRole()
    		);
    }
    
    private User findUser(Long id) {
        return userRepository.findByIdAndActiveTrue(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuário", id));
    }
}