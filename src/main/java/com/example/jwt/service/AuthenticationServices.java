package com.example.jwt.service;

import com.example.jwt.request.SingInRequest;

public interface AuthenticationServices {
     String login(SingInRequest request);
}
