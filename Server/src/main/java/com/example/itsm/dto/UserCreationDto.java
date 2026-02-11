package com.example.itsm.dto;

import com.example.itsm.model.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCreationDto {
 private String firstName;
 private String lastName;
 private String email;
 private UserRole role;
 private String department;
 private long manager_id;
 private String jira_id;
}
