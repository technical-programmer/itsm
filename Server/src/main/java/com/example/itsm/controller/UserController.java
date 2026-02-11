package com.example.itsm.controller;

import com.example.itsm.dto.UserResponseDto;
import com.example.itsm.dto.UserUpdateDto;
import com.example.itsm.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getCurrentUser() {
        return ResponseEntity.ok(userService.getCurrentUser());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        // Let the GlobalExceptionHandler handle "User not found" errors
        // instead of a generic badRequest().
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(
            @PathVariable Long id,
            @RequestBody UserUpdateDto updateDto
    ) {
        // The service now handles permission checks and duplicate logic.
        return ResponseEntity.ok(userService.updateUser(id, updateDto));
    }

    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasAuthority('DIRECTOR')") // Optional: double check at controller level
    public ResponseEntity<?> deleteUserPermanently(@PathVariable Long id) {
        userService.deleteUserPermanently(id);
        return ResponseEntity.ok(Map.of("message", "User deleted permanently"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        // Returning a message is usually friendlier for the frontend than 204 No Content
        return ResponseEntity.ok(Map.of("message", "User deactivated successfully"));
    }

    @PutMapping("/{id}/reactivate")
    public ResponseEntity<?> reactivateUser(@PathVariable Long id) {
        userService.reactivateUser(id);
        return ResponseEntity.ok(Map.of("message", "User reactivated successfully"));
    }

    // --- FIXED METHODS BELOW ---

    @PostMapping("/{id}/promote")
    public ResponseEntity<?> promoteUser(@PathVariable Long id) {
        // FIX: Removed 'promoterId' from body. Service gets it from Context.
        userService.promoteUser(id);
        return ResponseEntity.ok(Map.of("message", "User promoted successfully"));
    }

    @PostMapping("/{id}/demote")
    public ResponseEntity<?> demoteUser(@PathVariable Long id) {
        // FIX: Removed 'demoterId' from body. Service gets it from Context.
        userService.demoteUser(id);
        return ResponseEntity.ok(Map.of("message", "User demoted successfully"));
    }
}