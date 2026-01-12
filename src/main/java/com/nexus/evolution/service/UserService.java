package com.nexus.evolution.service;

import java.util.List;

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
	
	public List<User> findAll(){
		return userRepository.findAll();
	}
}
