package com.example.jwt.service.imp;

import com.example.jwt.enity.UserEntity;
import com.example.jwt.repository.UserRepository;
import com.example.jwt.request.SingInRequest;
import com.example.jwt.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthenticationServicesImpTest {
    private static final String JWT_KEY = "zYg7Tn/p9Fg7DJYUv98qshMvACK4Pojv9kMjUtFQKsM=";

    @Test
    void providedStudentCredentialsAuthenticateAndProduceUsableJwt() {
        UserEntity student = new UserEntity();
        student.setEmail("student@example.com");
        student.setPassword(new BCryptPasswordEncoder().encode("123456"));

        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByEmail("student@example.com")).thenReturn(List.of(student));

        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "jwtKey", JWT_KEY);
        AuthenticationServicesImp authenticationServices = new AuthenticationServicesImp(
                userRepository, new BCryptPasswordEncoder(), jwtUtil);

        String token = authenticationServices.login(
                new SingInRequest("student@example.com", "123456"));

        assertTrue(token != null && !token.isBlank());
        assertEquals("student@example.com", jwtUtil.decodeJwtKey(token));
    }

    @Test
    void rejectsIncorrectPasswordForProvidedStudentAccount() {
        UserEntity student = new UserEntity();
        student.setEmail("student@example.com");
        student.setPassword(new BCryptPasswordEncoder().encode("123456"));

        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByEmail("student@example.com")).thenReturn(List.of(student));

        AuthenticationServicesImp authenticationServices = new AuthenticationServicesImp(
                userRepository, new BCryptPasswordEncoder(), new JwtUtil());
        assertEquals("", authenticationServices.login(
                new SingInRequest("student@example.com", "wrong-password")));
    }
}
