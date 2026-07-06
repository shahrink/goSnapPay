package com.gosnappay.auth;

import com.gosnappay.auth.dto.AuthRequest;
import com.gosnappay.auth.dto.LoginResponse;
import com.gosnappay.auth.dto.RegisterRequest;
import com.gosnappay.auth.model.User;
import com.gosnappay.jwt.JWTService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private final JWTService jwtService;

    @Autowired
    private final AuthenticationManager authenticationManager;

    public User register(RegisterRequest registerRequest) {
        String username = registerRequest.getUsername();
        String rawPassword = registerRequest.getPassword();
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(rawPassword));
        newUser.setRole(registerRequest.getRole());
        return userRepository.save(newUser);
    }

    public LoginResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow();
        String jwtToken = jwtService.generateToken(user);
        LoginResponse authResponse = new LoginResponse();
        authResponse.setUsername(request.getUsername());
        authResponse.setToken(jwtToken);
        return authResponse;
    }


}
