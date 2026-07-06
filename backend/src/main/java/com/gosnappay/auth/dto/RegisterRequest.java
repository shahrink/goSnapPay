package com.gosnappay.auth.dto;

import com.gosnappay.auth.model.UserType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    public String username;
    public String password;
    public UserType role;
}
