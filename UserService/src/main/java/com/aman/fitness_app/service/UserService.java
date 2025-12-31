package com.aman.fitness_app.service;

import com.aman.fitness_app.dto.RegisterRequest;
import com.aman.fitness_app.dto.UserResponse;
import com.aman.fitness_app.entity.Users;
import com.aman.fitness_app.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private UserRepository userRepository;
    public UserService(UserRepository userRepository){
        this.userRepository=userRepository;
    }

    public UserResponse register(RegisterRequest request) {
        if(userRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("User already exists ");
        }
        // saving data into DataBase
        Users user= new Users();
        user.setEmail(request.getEmail());
        user.setFirstname(request.getFirstName());
        user.setLastname(request.getLastName());
        user.setPassword(request.getPassword());

        Users savedUser= userRepository.save(user);
        // Giving Response to the User after data saved
        UserResponse userResponse= new UserResponse();
        userResponse.setId(savedUser.getId());
        userResponse.setEmail(savedUser.getEmail());
        userResponse.setPassword(savedUser.getPassword());
        userResponse.setFirstname(savedUser.getFirstname());
        userResponse.setLastname(savedUser.getLastname());
        userResponse.setCreatedAt(savedUser.getCreatedAt());
        userResponse.setUpdatedAt(savedUser.getUpdatedAt());

        return userResponse;
    }

    public UserResponse getUserProfile(String userId) {
        Users users=userRepository.findById(userId)
                .orElseThrow(()->new RuntimeException("User Not found"));

        UserResponse userResponse = new UserResponse();
        userResponse.setId(users.getId());
        userResponse.setEmail(users.getEmail());
        userResponse.setFirstname(users.getFirstname());
        userResponse.setLastname(users.getLastname());
        userResponse.setCreatedAt(users.getCreatedAt());
        userResponse.setUpdatedAt(users.getUpdatedAt());
        userResponse.setPassword(users.getPassword());
        return userResponse;
    }

    public Boolean existById(String userId) {
        return userRepository.existsById(userId);
    }
}