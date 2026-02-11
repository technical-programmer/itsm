package com.example.itsm.service;

import com.example.itsm.dto.DailyTaskDto;
import com.example.itsm.dto.DailyTaskSheetRequestDto;
import com.example.itsm.dto.DailyTaskSheetResponseDto;
import com.example.itsm.model.*;
import com.example.itsm.repository.DailyTaskSheetRepository;
import com.example.itsm.repository.UserRepository;
import com.example.itsm.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DailyTaskSheetService {

    private final DailyTaskSheetRepository taskSheetRepository;
    private final UserRepository userRepository;
    private final CustomUserDetailsService userDetailsService;

    @Transactional
    public DailyTaskSheetResponseDto createTaskSheet(DailyTaskSheetRequestDto requestDto) {
        User currentUser = getCurrentUser();

        // Check if task sheet already exists for this date
        if (taskSheetRepository.existsByUserIdAndTaskDate(currentUser.getUser_id(), requestDto.getTaskDate())) {
            throw new RuntimeException("Task sheet already exists for this date");
        }

//        // Calculate total planned hours
//        BigDecimal totalHours = requestDto.getTasks().stream()
//                .map(DailyTaskDto::getPlannedHours)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Create task sheet
        DailyTaskSheet taskSheet = DailyTaskSheet.builder()
                .userId(currentUser.getUser_id())
                .taskDate(requestDto.getTaskDate())
                .status(DailyTaskSheet.TaskSheetStatus.DRAFT)
//                .totalHours(totalHours)
                .comments(requestDto.getComments())
                .build();

        // Create tasks
        List<DailyTask> tasks = requestDto.getTasks().stream()
                .map(taskDto -> DailyTask.builder()
                        .taskSheet(taskSheet)
                        .taskDescription(taskDto.getTaskDescription())
//                        .plannedHours(taskDto.getPlannedHours())
//                        .actualHours(taskDto.getActualHours())
                        .status(taskDto.getStatus() != null ? taskDto.getStatus() : DailyTask.TaskStatus.PENDING)
                        .priority(taskDto.getPriority() != null ? taskDto.getPriority() : DailyTask.TaskPriority.MEDIUM)
                        .completionPercentage(taskDto.getCompletionPercentage() != null ? taskDto.getCompletionPercentage() : 0)
                        .notes(taskDto.getNotes())
                        .build())
                .collect(Collectors.toList());

        taskSheet.setTasks(tasks);

        DailyTaskSheet savedTaskSheet = taskSheetRepository.save(taskSheet);
        return mapToResponseDto(savedTaskSheet);
    }

    @Transactional(readOnly = true)
    public List<DailyTaskSheetResponseDto> getMyTaskSheets() {
        User currentUser = getCurrentUser();
        List<DailyTaskSheet> taskSheets = taskSheetRepository.findByUserId(currentUser.getUser_id());
        return taskSheets.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DailyTaskSheetResponseDto getTaskSheetById(Long taskSheetId) {
        DailyTaskSheet taskSheet = taskSheetRepository.findById(taskSheetId)
                .orElseThrow(() -> new RuntimeException("Task sheet not found"));

        User currentUser = getCurrentUser();
        if (!canAccessTaskSheet(currentUser, taskSheet)) {
            throw new RuntimeException("You don't have permission to access this task sheet");
        }

        return mapToResponseDto(taskSheet);
    }

    @Transactional
    public DailyTaskSheetResponseDto updateTaskSheet(Long taskSheetId, DailyTaskSheetRequestDto requestDto) {
        DailyTaskSheet taskSheet = taskSheetRepository.findById(taskSheetId)
                .orElseThrow(() -> new RuntimeException("Task sheet not found"));

        User currentUser = getCurrentUser();
        if (!taskSheet.getUserId().equals(currentUser.getUser_id())) {
            throw new RuntimeException("You can only update your own task sheets");
        }

        if (taskSheet.getStatus() != DailyTaskSheet.TaskSheetStatus.DRAFT) {
            throw new RuntimeException("Can only update draft task sheets");
        }

        // Update task sheet
        taskSheet.setComments(requestDto.getComments());

        // Clear existing tasks and add new ones
        taskSheet.getTasks().clear();

        List<DailyTask> newTasks = requestDto.getTasks().stream()
                .map(taskDto -> DailyTask.builder()
                        .taskSheet(taskSheet)
                        .taskDescription(taskDto.getTaskDescription())
//                        .plannedHours(taskDto.getPlannedHours())
//                        .actualHours(taskDto.getActualHours())
                        .status(taskDto.getStatus() != null ? taskDto.getStatus() : DailyTask.TaskStatus.PENDING)
                        .priority(taskDto.getPriority() != null ? taskDto.getPriority() : DailyTask.TaskPriority.MEDIUM)
                        .completionPercentage(taskDto.getCompletionPercentage() != null ? taskDto.getCompletionPercentage() : 0)
                        .notes(taskDto.getNotes())
                        .build())
                .collect(Collectors.toList());

        taskSheet.getTasks().addAll(newTasks);

        // Recalculate total hours
//        BigDecimal totalHours = newTasks.stream()
//                .map(DailyTask::getPlannedHours)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
//        taskSheet.setTotalHours(totalHours);

        DailyTaskSheet updated = taskSheetRepository.save(taskSheet);
        return mapToResponseDto(updated);
    }

    @Transactional
    public DailyTaskSheetResponseDto submitTaskSheet(Long taskSheetId) {
        DailyTaskSheet taskSheet = taskSheetRepository.findById(taskSheetId)
                .orElseThrow(() -> new RuntimeException("Task sheet not found"));

        User currentUser = getCurrentUser();
        if (!taskSheet.getUserId().equals(currentUser.getUser_id())) {
            throw new RuntimeException("You can only submit your own task sheets");
        }

        if (taskSheet.getStatus() != DailyTaskSheet.TaskSheetStatus.DRAFT) {
            throw new RuntimeException("Task sheet is already submitted");
        }

        taskSheet.setStatus(DailyTaskSheet.TaskSheetStatus.SUBMITTED);
        taskSheet.setSubmittedAt(LocalDateTime.now());

        DailyTaskSheet updated = taskSheetRepository.save(taskSheet);
        return mapToResponseDto(updated);
    }

    @Transactional
    public DailyTaskSheetResponseDto approveTaskSheet(Long taskSheetId, String managerComments) {
        DailyTaskSheet taskSheet = taskSheetRepository.findById(taskSheetId)
                .orElseThrow(() -> new RuntimeException("Task sheet not found"));

        User currentUser = getCurrentUser();

        // Only Managers and Directors can approve
        UserRole userRole = currentUser.getRole().getName();
        if (userRole != UserRole.MANAGER && userRole != UserRole.DIRECTOR) {
            throw new RuntimeException("You don't have permission to approve task sheets");
        }

        if (taskSheet.getStatus() != DailyTaskSheet.TaskSheetStatus.SUBMITTED) {
            throw new RuntimeException("Can only approve submitted task sheets");
        }

        taskSheet.setStatus(DailyTaskSheet.TaskSheetStatus.APPROVED);
        taskSheet.setApprovedAt(LocalDateTime.now());
        taskSheet.setApprovedBy(currentUser.getUser_id());
        taskSheet.setManagerComments(managerComments);

        DailyTaskSheet updated = taskSheetRepository.save(taskSheet);
        return mapToResponseDto(updated);
    }

    @Transactional
    public DailyTaskSheetResponseDto rejectTaskSheet(Long taskSheetId, String managerComments) {
        DailyTaskSheet taskSheet = taskSheetRepository.findById(taskSheetId)
                .orElseThrow(() -> new RuntimeException("Task sheet not found"));

        User currentUser = getCurrentUser();

        // Only Managers and Directors can reject - FIXED
        UserRole userRole = currentUser.getRole().getName();
        if (userRole != UserRole.MANAGER && userRole != UserRole.DIRECTOR) {
            throw new RuntimeException("You don't have permission to reject task sheets");
        }

        if (taskSheet.getStatus() != DailyTaskSheet.TaskSheetStatus.SUBMITTED) {
            throw new RuntimeException("Can only reject submitted task sheets");
        }

        taskSheet.setStatus(DailyTaskSheet.TaskSheetStatus.REJECTED);
        taskSheet.setManagerComments(managerComments);

        DailyTaskSheet updated = taskSheetRepository.save(taskSheet);
        return mapToResponseDto(updated);
    }

    @Transactional(readOnly = true)
    public List<DailyTaskSheetResponseDto> getPendingApprovals() {
        User currentUser = getCurrentUser();

        // Only Managers and Directors can see pending approvals - FIXED
        UserRole userRole = currentUser.getRole().getName();
        if (userRole != UserRole.MANAGER && userRole != UserRole.DIRECTOR) {
            throw new RuntimeException("You don't have permission to view pending approvals");
        }

        List<DailyTaskSheet> taskSheets = taskSheetRepository.findByStatus(DailyTaskSheet.TaskSheetStatus.SUBMITTED);

        // Filter based on role - FIXED
        if (userRole == UserRole.MANAGER) {
            // Managers can only see their team members' task sheets
            taskSheets = taskSheets.stream()
                    .filter(taskSheet -> {
                        User employee = userRepository.findById(taskSheet.getUserId()).orElse(null);
                        return employee != null &&
                                employee.getManagerId() != null &&
                                employee.getManagerId().equals(currentUser.getUser_id());
                    })
                    .collect(Collectors.toList());
        }
        // Directors can see all

        return taskSheets.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteTaskSheet(Long taskSheetId) {
        DailyTaskSheet taskSheet = taskSheetRepository.findById(taskSheetId)
                .orElseThrow(() -> new RuntimeException("Task sheet not found"));

        User currentUser = getCurrentUser();
        if (!taskSheet.getUserId().equals(currentUser.getUser_id())) {
            throw new RuntimeException("You can only delete your own task sheets");
        }

        if (taskSheet.getStatus() != DailyTaskSheet.TaskSheetStatus.DRAFT) {
            throw new RuntimeException("Can only delete draft task sheets");
        }

        taskSheetRepository.delete(taskSheet);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = authentication.getName();
        return userDetailsService.getUserByEmail(currentUserEmail);
    }

    private boolean canAccessTaskSheet(User currentUser, DailyTaskSheet taskSheet) {
        // Users can access their own task sheets
        if (taskSheet.getUserId().equals(currentUser.getUser_id())) {
            return true;
        }

        // Managers can access their team members' task sheets
        UserRole userRole = currentUser.getRole().getName();
        if (userRole == UserRole.MANAGER) {
            User employee = userRepository.findById(taskSheet.getUserId()).orElse(null);
            return employee != null &&
                    employee.getManagerId() != null &&
                    employee.getManagerId().equals(currentUser.getUser_id());
        }

        // Directors can access all task sheets - FIXED
        return userRole == UserRole.DIRECTOR;
    }

    private DailyTaskSheetResponseDto mapToResponseDto(DailyTaskSheet taskSheet) {
        User user = userRepository.findById(taskSheet.getUserId()).orElse(null);
        String approvedByName = null;

        if (taskSheet.getApprovedBy() != null) {
            User approver = userRepository.findById(taskSheet.getApprovedBy()).orElse(null);
            if (approver != null) {
                approvedByName = approver.getFirstName() + " " + approver.getLastName();
            }
        }

        List<DailyTaskDto> taskDtos = taskSheet.getTasks().stream()
                .map(task -> DailyTaskDto.builder()
                        .taskId(task.getTaskId())
                        .taskDescription(task.getTaskDescription())
//                        .plannedHours(task.getPlannedHours())
//                        .actualHours(task.getActualHours())
                        .status(task.getStatus())
                        .priority(task.getPriority())
                        .completionPercentage(task.getCompletionPercentage())
                        .notes(task.getNotes())
                        .build())
                .collect(Collectors.toList());

        return DailyTaskSheetResponseDto.builder()
                .taskSheetId(taskSheet.getTaskSheetId())
                .userId(taskSheet.getUserId())
                .userFullName(user != null ? user.getFirstName() + " " + user.getLastName() : "Unknown")
                .userEmail(user != null ? user.getEmail() : "")
                .taskDate(taskSheet.getTaskDate())
                .status(taskSheet.getStatus())
                .totalHours(taskSheet.getTotalHours())
                .comments(taskSheet.getComments())
                .managerComments(taskSheet.getManagerComments())
                .createdAt(taskSheet.getCreatedAt())
                .submittedAt(taskSheet.getSubmittedAt())
                .approvedAt(taskSheet.getApprovedAt())
                .approvedBy(taskSheet.getApprovedBy())
                .approvedByName(approvedByName)
                .tasks(taskDtos)
                .build();
    }
}