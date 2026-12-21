package com.backend.hackforge.service;

import com.backend.hackforge.dto.request.LoginRequest;
import com.backend.hackforge.dto.request.RegisterRequest;
import com.backend.hackforge.dto.response.AuthResponse;
import com.backend.hackforge.entity.User;
import com.backend.hackforge.repository.UserRepository;
import com.backend.hackforge.security.JwtService;
import com.hackforge.backend.enums.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,JwtService jwtService) {
        this.passwordEncoder=passwordEncoder;
        this.jwtService=jwtService;
        this.userRepository=userRepository;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request){
        UserRole role=switch (request.getRole()){
            case "PARTICIPANT"->UserRole.PARTICIPANT;
            case "ORGANIZER"->UserRole.ORGANIZER;
            case "JUDGE"->UserRole.JUDGE;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose Participant or Organizer");
        };
        String email=request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.findByEmail(email).isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
        }
        User user=new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.PARTICIPANT);
        user.setName(request.getName().trim());
        userRepository.save(user);
        return generateAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return generateAuthResponse(user);
    }
    private AuthResponse generateAuthResponse(User user){
        String token= jwtService.generateToken(user.getEmail());
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                token
        );
        }

}
