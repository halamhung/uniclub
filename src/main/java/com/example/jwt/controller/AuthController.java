package com.example.jwt.controller;

import com.example.jwt.request.SingInRequest;
import com.example.jwt.response.BaseResponse;
import com.example.jwt.response.LoginResponse;
import com.example.jwt.service.AuthenticationServices;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationServices authenticationServices;

    public AuthController(AuthenticationServices authenticationServices) {
        this.authenticationServices = authenticationServices;
    }

    @PostMapping("/sign-in")
    public ResponseEntity<BaseResponse> signIn(@RequestBody SingInRequest request) {
        String token = authenticationServices.login(request);
        BaseResponse baseResponse = new BaseResponse();
        if (token == null || token.isBlank()) {
            baseResponse.setCode(HttpStatus.UNAUTHORIZED.value());
            baseResponse.setMessage("Email hoặc mật khẩu không đúng");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(baseResponse);
        }

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(token);
        baseResponse.setData(loginResponse);
        baseResponse.setMessage("Đăng nhập thành công");
        return ResponseEntity.ok(baseResponse);
    }
}
