package com.example.itsm.dto;

import com.example.itsm.model.UserRole;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponseDto {
    private String token;
    private String firstName;
    private UserRole role;
    private String lastName;
    private String email;
    private String  id;
    private String message;

}
