package com.example.jwt.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    private String Username;
    private String Password;
}
