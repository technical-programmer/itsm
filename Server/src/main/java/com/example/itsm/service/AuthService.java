package com.example.itsm.service;

import com.example.itsm.dto.AuthResponseDto;
import com.example.itsm.dto.LoginRequestDto;
import com.example.itsm.dto.RegisterRequestDto;
import com.example.itsm.model.*;
import com.example.itsm.repository.*;
import com.example.itsm.security.CustomUserDetailsService;
import com.example.itsm.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Builder
public class AuthService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    @Transactional
    public AuthResponseDto register(RegisterRequestDto request, HttpServletRequest httpRequest) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Find or Create Department
        if (request.getDepartment() != null) {
            Department dept = departmentRepository.findByName(request.getDepartment())
                    .orElseGet(() -> departmentRepository.save(new Department(request.getDepartment())));
            user.setDepartment(dept);
        }

        // Find or Create Role
        Role role = roleRepository.findByName(request.getRole())
                .orElseGet(() -> roleRepository.save(new Role(request.getRole())));
        user.setRole(role);

        // Create Employment Details
        EmploymentDetails details = new EmploymentDetails();
        String type = request.getEmploymentType() != null ? request.getEmploymentType() : "FULL_TIME";
        details.setEmploymentType(type);
        if ("CONTRACT".equals(type)) {
            int months = request.getContractMonths() > 0 ? request.getContractMonths() : 6;
            details.setExpiryDate(LocalDateTime.now().plusMonths(months));
        }
        user.setEmploymentDetails(details);

        user.setManagerId(request.getManager_id());
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setClientIpAddress(getClientIp(httpRequest));

        User savedUser = userRepository.save(user);

        return AuthResponseDto.builder()
                .message("User registered successfully")
                .id(String.valueOf(savedUser.getUser_id()))
                .email(savedUser.getEmail())
                .role(savedUser.getRole().getName())
                .firstName(savedUser.getFirstName())
                .lastName(savedUser.getLastName())
                .build();
    }

    @Transactional
    public AuthResponseDto login(LoginRequestDto request, HttpServletRequest httpRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userDetailsService.getUserByEmail(request.getEmail());
        if (!user.isActive()) throw new RuntimeException("User inactive");

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String jwtToken = jwtService.generateToken(userDetails);

        user.setClientIpAddress(getClientIp(httpRequest));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        return AuthResponseDto.builder()
                .token(jwtToken)
                .email(user.getEmail())
                .role(user.getRole().getName())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .id(String.valueOf(user.getUser_id()))
                .message("Login successful")
                .build();
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        return (xfHeader == null) ? request.getRemoteAddr() : xfHeader.split(",")[0];
    }
}