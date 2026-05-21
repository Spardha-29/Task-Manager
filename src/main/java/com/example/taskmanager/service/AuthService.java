package com.example.taskmanager.service;

import com.example.taskmanager.dto.AuthRequestDto;
import com.example.taskmanager.enums.Role;
import com.example.taskmanager.model.User;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public String login(String email, String password){
        User user= userRepository.findByEmail(email)
                .orElseThrow(()-> new RuntimeException("Invalid Credentials"));

        boolean passwordMatches= passwordEncoder.matches(password,user.getPassword());
        if(!passwordMatches){
            throw new RuntimeException("Invalid Credentials");
        }

        return jwtUtil.generateToken(email);
    }

    public void signup(AuthRequestDto request){

        //1.Check if user already exists
        if(userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new RuntimeException( "User already Exists!!");
        }

        //2.Hash password
        String hashedPassword= passwordEncoder.encode(request.getPassword());

        //3.Create user
        User user =new User();
        user.setName(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(hashedPassword);
        user.setRole(Role.USER);
        //4.Save user
        userRepository.save(user);
    }
}
