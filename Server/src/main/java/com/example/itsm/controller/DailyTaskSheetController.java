package com.example.itsm.controller;

import com.example.itsm.dto.DailyTaskSheetRequestDto;
import com.example.itsm.dto.DailyTaskSheetResponseDto;
import com.example.itsm.service.DailyTaskSheetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/task-sheets")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DailyTaskSheetController {

    private final DailyTaskSheetService taskSheetService;

    @PostMapping
    public ResponseEntity<?> createTaskSheet(@Valid @RequestBody DailyTaskSheetRequestDto requestDto) {
        try {
            DailyTaskSheetResponseDto response = taskSheetService.createTaskSheet(requestDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/my-tasks")
    public ResponseEntity<List<DailyTaskSheetResponseDto>> getMyTaskSheets() {
        List<DailyTaskSheetResponseDto> taskSheets = taskSheetService.getMyTaskSheets();
        return ResponseEntity.ok(taskSheets);
    }

    @GetMapping("/{taskSheetId}")
    public ResponseEntity<?> getTaskSheetById(@PathVariable Long taskSheetId) {
        try {
            DailyTaskSheetResponseDto response = taskSheetService.getTaskSheetById(taskSheetId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @PutMapping("/{taskSheetId}")
    public ResponseEntity<?> updateTaskSheet(
            @PathVariable Long taskSheetId,
            @Valid @RequestBody DailyTaskSheetRequestDto requestDto) {
        try {
            DailyTaskSheetResponseDto response = taskSheetService.updateTaskSheet(taskSheetId, requestDto);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{taskSheetId}/submit")
    public ResponseEntity<?> submitTaskSheet(@PathVariable Long taskSheetId) {
        try {
            DailyTaskSheetResponseDto response = taskSheetService.submitTaskSheet(taskSheetId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{taskSheetId}/approve")
    public ResponseEntity<?> approveTaskSheet(
            @PathVariable Long taskSheetId,
            @RequestBody(required = false) Map<String, String> body) {
        try {
            String managerComments = body != null ? body.get("managerComments") : null;
            DailyTaskSheetResponseDto response = taskSheetService.approveTaskSheet(taskSheetId, managerComments);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{taskSheetId}/reject")
    public ResponseEntity<?> rejectTaskSheet(
            @PathVariable Long taskSheetId,
            @RequestBody(required = false) Map<String, String> body) {
        try {
            String managerComments = body != null ? body.get("managerComments") : null;
            DailyTaskSheetResponseDto response = taskSheetService.rejectTaskSheet(taskSheetId, managerComments);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/pending-approvals")
    public ResponseEntity<?> getPendingApprovals() {
        try {
            List<DailyTaskSheetResponseDto> taskSheets = taskSheetService.getPendingApprovals();
            return ResponseEntity.ok(taskSheets);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
    }

    @DeleteMapping("/{taskSheetId}")
    public ResponseEntity<?> deleteTaskSheet(@PathVariable Long taskSheetId) {
        try {
            taskSheetService.deleteTaskSheet(taskSheetId);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Task sheet deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}