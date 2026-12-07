package com.college.hostel.entity;

import com.college.hostel.util.ValidationPatterns;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "HostelStudents")
public class HostelStudent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "StudentID")
    private Integer studentId;

    @NotBlank(message = "Student name must not be blank")
    @Size(max = 100)
    @Column(name = "StudentName", nullable = false, length = 100)
    private String studentName;

    @NotBlank
    @Pattern(regexp = ValidationPatterns.ROOM_REGEX, message = ValidationPatterns.ROOM_MESSAGE)
    @Size(max = 10)
    @Column(name = "RoomNumber", nullable = false, length = 10)
    private String roomNumber;

    @NotNull
    @Column(name = "AdmissionDate", nullable = false)
    private LocalDate admissionDate;

    @NotNull
    @DecimalMin(value = "0.00", message = "FeesPaid must be non-negative")
    @Column(name = "FeesPaid", nullable = false, precision = 10, scale = 2)
    private BigDecimal feesPaid;

    @NotNull
    @DecimalMin(value = "0.00", message = "PendingFees must be non-negative")
    @Column(name = "PendingFees", nullable = false, precision = 10, scale = 2)
    private BigDecimal pendingFees;

    public HostelStudent() {}

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public LocalDate getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(LocalDate admissionDate) { this.admissionDate = admissionDate; }
    public BigDecimal getFeesPaid() { return feesPaid; }
    public void setFeesPaid(BigDecimal feesPaid) { this.feesPaid = feesPaid; }
    public BigDecimal getPendingFees() { return pendingFees; }
    public void setPendingFees(BigDecimal pendingFees) { this.pendingFees = pendingFees; }
}
