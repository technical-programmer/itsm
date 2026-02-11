package com.example.itsm.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "employment_details")
@Audited
public class EmploymentDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String employmentType;


    private LocalDateTime expiryDate;
}