package com.nexus.evolution.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import com.nexus.evolution.entity.User;
import com.nexus.evolution.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User create(User user) {
        return userRepository.save(user);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public User update(User user) {
        // No Spring Data JPA, o .save() atualiza se o ID já existir no banco
        return userRepository.save(user);
    }

    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
}