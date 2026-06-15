package com.dollop.smartschoolbharat.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.enums.UserStatus;
import com.dollop.smartschoolbharat.repository.UserRepository;
import com.dollop.smartschoolbharat.request.UserRegistrationRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.service.interfaces.UserService;

@Service
	public class UserServiceImpl implements UserService {
	@Autowired
	private  UserRepository userRepository;
	@Override
    public ApiResponse<Void> createUser(UserRegistrationRequest user) {
        return  ApiResponse.<Void>builder()
        		.message("create user successfully")
        		.status(true)
        		.build();
    }

    @Override
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }
    
    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> getUserByMobile(String mobile) {
        return userRepository.findByMobile(mobile);
    }

    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }

    @Override
    public boolean existsByMobile(String mobile) {
        return userRepository.existsByMobile(mobile);
    }

    @Override
    public User updateUserStatus(Long userId, String status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(UserStatus.valueOf(status));
        return userRepository.save(user);
    }

}
