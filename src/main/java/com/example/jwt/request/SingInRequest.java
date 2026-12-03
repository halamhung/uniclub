package com.example.jwt.request;

public record SingInRequest(
        String email,
        String password
) {

}
