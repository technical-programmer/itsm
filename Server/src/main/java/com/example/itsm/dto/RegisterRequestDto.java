package com.example.itsm.dto;

import com.example.itsm.model.UserRole;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDto {

    @NotBlank(message = "First name is required.")
    private String firstName;
    @NotBlank(message = "last name is required")
    private String lastName;
    @Email(message = "email should be valid")
    @NotBlank(message = "email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
    // for storing roles
    @NotNull(message = "user role is required")
    @Enumerated(EnumType.STRING)
    private UserRole role;
    @Positive(message = "manager selection is required")
    private long manager_id;
    @NotNull(message = "department  is required")
    private String department;
    @Size(max = 20 , message = "jira id can not exceed 20 character")
    private String jira_id;
    private  String employmentType;
    private int contractMonths;
}
