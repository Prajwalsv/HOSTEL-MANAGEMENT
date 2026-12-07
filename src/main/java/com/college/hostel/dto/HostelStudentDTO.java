package com.college.hostel.dto;

import com.college.hostel.util.ValidationPatterns;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class HostelStudentDTO {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer studentId;

    @NotBlank(message = "Student name must not be blank")
    @Size(max = 100, message = "Student name max 100 characters")
    private String studentName;

    @NotBlank(message = "Room number must not be blank")
    @Pattern(regexp = ValidationPatterns.ROOM_REGEX, message = ValidationPatterns.ROOM_MESSAGE)
    private String roomNumber;

    @NotNull(message = "Admission date is required")
    @PastOrPresent(message = "Admission date cannot be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate admissionDate;

    /** Input for the calculation PendingFees = TotalFees - FeesPaid (not stored in DB). */
    @NotNull(message = "Total fees is required")
    @DecimalMin(value = "0.00", message = "Total fees must be non-negative")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal totalFees;

    @NotNull(message = "Fees paid is required")
    @DecimalMin(value = "0.00", message = "Fees paid must be non-negative")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal feesPaid;

    /** Calculated by the service; ignored if sent by the client. */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private BigDecimal pendingFees;

    public HostelStudentDTO() {}

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public LocalDate getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(LocalDate admissionDate) { this.admissionDate = admissionDate; }
    public BigDecimal getTotalFees() { return totalFees; }
    public void setTotalFees(BigDecimal totalFees) { this.totalFees = totalFees; }
    public BigDecimal getFeesPaid() { return feesPaid; }
    public void setFeesPaid(BigDecimal feesPaid) { this.feesPaid = feesPaid; }
    public BigDecimal getPendingFees() { return pendingFees; }
    public void setPendingFees(BigDecimal pendingFees) { this.pendingFees = pendingFees; }
}
