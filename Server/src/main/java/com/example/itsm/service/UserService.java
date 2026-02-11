package com.example.itsm.service;

import com.example.itsm.dto.UserResponseDto;
import com.example.itsm.dto.UserUpdateDto;
import com.example.itsm.model.*;
import com.example.itsm.repository.*;
import com.example.itsm.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final CustomUserDetailsService userDetailsService;
    private final DepartmentRepository departmentRepository;
    private final RoleRepository roleRepository;

    // Get all users based on who's logged in
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        User currentUser = getCurrentAuthenticatedUser();
        UserRole currentRole = currentUser.getRole().getName();
        List<User> users;

        if (currentRole == UserRole.DIRECTOR) {
            // directors can see themselves, managers and employees
            users = userRepository.findAll().stream()
                    .filter(user -> user.getRole().getName() != UserRole.DIRECTOR ||
                            user.getUser_id().equals(currentUser.getUser_id()))
                    .collect(Collectors.toList());
        } else if (currentRole == UserRole.MANAGER) {
            // managers see themselves and their employees
            users = userRepository.findByManagerId(currentUser.getUser_id()).stream()
                    .filter(user -> user.getRole().getName() == UserRole.EMPLOYEE)
                    .collect(Collectors.toList());
            // add manager themselves to the list
            users.add(0, currentUser);
        } else {
            // employees see themselves
            users = List.of(currentUser);
        }

        return users.stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User currentUser = getCurrentAuthenticatedUser();
        if (!canAccessUser(currentUser, user)) {
            throw new AccessDeniedException("You do not have permission to view this user.");
        }

        return mapToResponseDto(user);
    }

    @Transactional(readOnly = true)
    public UserResponseDto getCurrentUser() {
        return mapToResponseDto(getCurrentAuthenticatedUser());
    }

    // update user info
    @Transactional
    public UserResponseDto updateUser(Long targetId, UserUpdateDto updateDto) {
        User targetUser = userRepository.findById(targetId)
                .orElseThrow(() -> new RuntimeException("Target user not found"));

        User currentUser = getCurrentAuthenticatedUser();

        if (!canManageUser(currentUser, targetUser)) {
            throw new AccessDeniedException("You do not have permission to update this user.");
        }

        targetUser.setFirstName(updateDto.getFirstName());
        targetUser.setLastName(updateDto.getLastName());
        targetUser.setEmail(updateDto.getEmail());

        if (updateDto.getDepartment() != null) {
            Department dept = departmentRepository.findByName(updateDto.getDepartment())
                    .orElse(null);

            if (dept == null) {
                dept = new Department(updateDto.getDepartment());
                dept = departmentRepository.saveAndFlush(dept);
            }

            targetUser.setDepartment(dept);
        }

        targetUser.setUpdatedBy(currentUser.getUser_id());
        targetUser.setUpdatedAt(LocalDateTime.now());

        return mapToResponseDto(userRepository.save(targetUser));
    }

    // deactivate a user
    @Transactional
    public void deactivateUser(Long id) {
        User currentUser = getCurrentAuthenticatedUser();
        User targetUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!canManageUser(currentUser, targetUser)) {
            throw new AccessDeniedException("You do not have permission to deactivate this user.");
        }

        targetUser.setActive(false);
        userRepository.save(targetUser);
    }

    // reactivate a user
    @Transactional
    public void reactivateUser(Long id) {
        User currentUser = getCurrentAuthenticatedUser();
        User targetUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!canManageUser(currentUser, targetUser)) {
            throw new AccessDeniedException("You do not have permission to reactivate this user.");
        }

        targetUser.setActive(true);

        // if contract employee, extend their expiry date
        EmploymentDetails details = targetUser.getEmploymentDetails();
        if (details != null && "CONTRACT".equals(details.getEmploymentType())) {
            if (details.getExpiryDate() != null && !details.getExpiryDate().isAfter(LocalDateTime.now())) {
                details.setExpiryDate(LocalDateTime.now().plusMonths(6));
            }
        }
        userRepository.save(targetUser);
    }

    // delete user permanently
    @Transactional
    public void deleteUserPermanently(Long id) {
        User currentUser = getCurrentAuthenticatedUser();
        User targetUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!canManageUser(currentUser, targetUser)) {
            throw new AccessDeniedException("You do not have permission to delete this user.");
        }

        userRepository.deleteById(id);
    }

    // promote user - directors can promote anyone, managers can promote their employees
    @Transactional
    public void promoteUser(Long targetId) {
        User currentUser = getCurrentAuthenticatedUser();
        User targetUser = userRepository.findById(targetId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // can't promote yourself
        if (currentUser.getUser_id().equals(targetUser.getUser_id())) {
            throw new AccessDeniedException("You cannot promote yourself.");
        }

        UserRole currentUserRole = currentUser.getRole().getName();
        UserRole targetUserRole = targetUser.getRole().getName();
        EmploymentDetails details = targetUser.getEmploymentDetails();

        if (currentUserRole == UserRole.DIRECTOR) {
            // directors can promote anyone
            if(targetUserRole == UserRole.EMPLOYEE) {
                // check if employee is contract first
                if (details != null && "CONTRACT".equals(details.getEmploymentType())) {
                    // contract -> full time employee (same role)
                    details.setEmploymentType("FULL_TIME");
                    details.setExpiryDate(null);
                } else {
                    // full time employee -> manager
                    setRole(targetUser, UserRole.MANAGER);
                }
            } else if (targetUserRole == UserRole.MANAGER) {
                setRole(targetUser, UserRole.DIRECTOR);
            } else {
                throw new IllegalStateException("User cannot be promoted further.");
            }
        } else if (currentUserRole == UserRole.MANAGER) {
            // managers can only promote employees they manage
            if (targetUserRole != UserRole.EMPLOYEE) {
                throw new AccessDeniedException("Managers can only promote Employees.");
            }

            // check if this manager supervises the employee
            if (targetUser.getManagerId() == null || !targetUser.getManagerId().equals(currentUser.getUser_id())) {
                throw new AccessDeniedException("You can only promote Employees you supervise.");
            }

            // check if employee is contract first
            if (details != null && "CONTRACT".equals(details.getEmploymentType())) {
                // contract -> full time employee (same role)
                details.setEmploymentType("FULL_TIME");
                details.setExpiryDate(null);
            } else {
                // full time employee -> manager
                setRole(targetUser, UserRole.MANAGER);
            }
        } else {
            // employees can't promote anyone
            throw new AccessDeniedException("You do not have permission to promote users.");
        }

        userRepository.save(targetUser);
    }

    // demote user - directors can demote anyone, managers can demote their employees to contract
    @Transactional
    public void demoteUser(Long targetId) {
        User currentUser = getCurrentAuthenticatedUser();
        User targetUser = userRepository.findById(targetId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // can't demote yourself
        if (currentUser.getUser_id().equals(targetUser.getUser_id())) {
            throw new AccessDeniedException("You cannot demote yourself.");
        }

        UserRole currentUserRole = currentUser.getRole().getName();
        UserRole targetUserRole = targetUser.getRole().getName();

        if (currentUserRole == UserRole.DIRECTOR) {
            // directors can demote anyone
            if(targetUserRole == UserRole.DIRECTOR) {
                setRole(targetUser, UserRole.MANAGER);
            } else if (targetUserRole == UserRole.MANAGER) {
                setRole(targetUser, UserRole.EMPLOYEE);
            } else if (targetUserRole == UserRole.EMPLOYEE) {
                // make them contract worker
                EmploymentDetails details = targetUser.getEmploymentDetails();
                if (details != null) {
                    details.setEmploymentType("CONTRACT");
                    details.setExpiryDate(LocalDateTime.now().plusMonths(3));
                }
            } else {
                throw new IllegalStateException("User cannot be demoted further.");
            }
        } else if (currentUserRole == UserRole.MANAGER) {
            // managers can demote employees they manage to contract
            if (targetUserRole != UserRole.EMPLOYEE) {
                throw new AccessDeniedException("Managers can only demote Employees.");
            }

            // verify this manager supervises the employee
            if (targetUser.getManagerId() == null || !targetUser.getManagerId().equals(currentUser.getUser_id())) {
                throw new AccessDeniedException("You can only demote Employees you supervise.");
            }

            // change to contract worker
            EmploymentDetails details = targetUser.getEmploymentDetails();
            if (details != null) {
                details.setEmploymentType("CONTRACT");
                details.setExpiryDate(LocalDateTime.now().plusMonths(3));
            }
        } else {
            // employees can't demote anyone
            throw new AccessDeniedException("You do not have permission to demote users.");
        }

        userRepository.save(targetUser);
    }

    // get currently logged in user
    private User getCurrentAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userDetailsService.getUserByEmail(auth.getName());
    }

    // assign role to user
    private void setRole(User user, UserRole roleEnum) {
        Role role = roleRepository.findByName(roleEnum)
                .orElse(null);

        if (role == null) {
            role = new Role(roleEnum);
            role = roleRepository.saveAndFlush(role);
        }

        user.setRole(role);
    }

    // check if current user can manage target user
    private boolean canManageUser(User currentUser, User targetUser) {
        // can't manage yourself
        if (currentUser.getUser_id().equals(targetUser.getUser_id())) {
            return false;
        }

        UserRole currentRole = currentUser.getRole().getName();
        UserRole targetRole = targetUser.getRole().getName();

        if (currentRole == UserRole.DIRECTOR) {
            // directors can manage managers and employees
            return targetRole == UserRole.MANAGER || targetRole == UserRole.EMPLOYEE;
        }

        if (currentRole == UserRole.MANAGER) {
            // managers can only manage employees they supervise
            return targetRole == UserRole.EMPLOYEE &&
                    targetUser.getManagerId() != null &&
                    targetUser.getManagerId().equals(currentUser.getUser_id());
        }

        // employees can't manage anyone
        return false;
    }

    // check if current user can view target user
    private boolean canAccessUser(User currentUser, User targetUser) {
        // can always view yourself
        if (currentUser.getUser_id().equals(targetUser.getUser_id())) {
            return true;
        }

        UserRole currentRole = currentUser.getRole().getName();
        UserRole targetRole = targetUser.getRole().getName();

        if (currentRole == UserRole.DIRECTOR) {
            // directors can view all except other directors
            return targetRole != UserRole.DIRECTOR;
        }

        if (currentRole == UserRole.MANAGER) {
            // managers can view employees they supervise
            return targetRole == UserRole.EMPLOYEE &&
                    targetUser.getManagerId() != null &&
                    targetUser.getManagerId().equals(currentUser.getUser_id());
        }

        // employees can only view themselves
        return false;
    }

    // convert user entity to response dto
    private UserResponseDto mapToResponseDto(User user) {
        return UserResponseDto.builder()
                .id(user.getUser_id())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .manager_id(user.getManagerId())
                .isActive(user.isActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .role(user.getRole() != null ? user.getRole().getName() : UserRole.EMPLOYEE)
                .department(user.getDepartment() != null ? user.getDepartment().getName() : "Unassigned")
                .employmentType(user.getEmploymentDetails() != null ?
                        user.getEmploymentDetails().getEmploymentType() : "UNKNOWN")
                .contractExpiryDate(user.getEmploymentDetails() != null ?
                        user.getEmploymentDetails().getExpiryDate() : null)
                .build();
    }
}