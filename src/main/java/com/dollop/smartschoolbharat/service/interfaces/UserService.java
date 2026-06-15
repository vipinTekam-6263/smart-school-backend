package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;
import java.util.Optional;

import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.request.UserRegistrationRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;

public interface UserService {
	public ApiResponse<Void> createUser(UserRegistrationRequest user);

    Optional<User> getUserById(Long userId);

    Optional<User> getUserByMobile(String mobile);

    Optional<User> getUserByEmail(String email);

    boolean existsByMobile(String mobile);

    User updateUserStatus(Long userId, String status);
    
    List<User> getAllUsers();

}
