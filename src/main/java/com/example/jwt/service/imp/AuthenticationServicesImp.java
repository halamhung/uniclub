package com.example.jwt.service.imp;

import com.example.jwt.enity.UserEntity;
import com.example.jwt.repository.UserRepository;
import com.example.jwt.request.SingInRequest;
import com.example.jwt.service.AuthenticationServices;
import com.example.jwt.utils.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthenticationServicesImp implements AuthenticationServices {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthenticationServicesImp(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public String login(SingInRequest singInRequest) {
        if (singInRequest == null
                || singInRequest.email() == null
                || singInRequest.email().isBlank()
                || singInRequest.password() == null
                || singInRequest.password().isBlank()) {
            return "";
        }

        List<UserEntity> list = userRepository.findByEmail(singInRequest.email());
        if (list.isEmpty()) {
            return "";
        }

        UserEntity userLogin = list.getFirst();
        if (userLogin.getPassword() == null
                || !passwordEncoder.matches(singInRequest.password(), userLogin.getPassword())) {
            return "";
        }
        String role = userLogin.getRole() == null ? null : userLogin.getRole().getName();
        return jwtUtil.generateToken(userLogin.getEmail(), role);
    }
}
