package com.college.hostel.service;

import com.college.hostel.dto.HostelStudentDTO;
import com.college.hostel.entity.HostelStudent;
import com.college.hostel.exception.ResourceNotFoundException;
import com.college.hostel.repository.HostelRepository;
import com.college.hostel.util.ValidationPatterns;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class HostelServiceImpl implements HostelService {

    private final HostelRepository repository;

    public HostelServiceImpl(HostelRepository repository) {
        this.repository = repository;
    }

    @Override
    public HostelStudentDTO addStudent(HostelStudentDTO dto) {
        HostelStudent entity = new HostelStudent();
        applyAndValidate(entity, dto);
        return toDto(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HostelStudentDTO> getAllStudents() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HostelStudentDTO getStudentById(Integer id) {
        return toDto(findOrThrow(id));
    }

    @Override
    public HostelStudentDTO updateStudent(Integer id, HostelStudentDTO dto) {
        HostelStudent entity = findOrThrow(id);
        applyAndValidate(entity, dto);
        return toDto(repository.save(entity));
    }

    @Override
    public void deleteStudent(Integer id) {
        repository.delete(findOrThrow(id));
    }

    // ---------------- Reports ----------------

    @Override
    @Transactional(readOnly = true)
    public List<HostelStudentDTO> getStudentsWithPendingFees() {
        return repository.findByPendingFeesGreaterThan(BigDecimal.ZERO)
                .stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HostelStudentDTO> getStudentsByRoom(String roomNo) {
        if (roomNo == null || !roomNo.trim().matches(ValidationPatterns.ROOM_REGEX)) {
            throw new IllegalArgumentException(ValidationPatterns.ROOM_MESSAGE);
        }
        return repository.findByRoomNumber(roomNo.trim().toUpperCase())
                .stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HostelStudentDTO> getAdmissionsBetween(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date must not be after end date");
        }
        return repository.findByAdmissionDateBetween(start, end)
                .stream().map(this::toDto).toList();
    }

    // ---------------- Helpers ----------------

    private HostelStudent findOrThrow(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hostel student not found with id: " + id));
    }

    /** Business rules: non-negative fees, room pattern, PendingFees = TotalFees - FeesPaid. */
    private void applyAndValidate(HostelStudent entity, HostelStudentDTO dto) {
        BigDecimal total = dto.getTotalFees();
        BigDecimal paid = dto.getFeesPaid();

        if (total.signum() < 0 || paid.signum() < 0) {
            throw new IllegalArgumentException("Fee values must be non-negative");
        }
        if (paid.compareTo(total) > 0) {
            throw new IllegalArgumentException("FeesPaid cannot be greater than TotalFees");
        }
        if (!dto.getRoomNumber().trim().matches(ValidationPatterns.ROOM_REGEX)) {
            throw new IllegalArgumentException(ValidationPatterns.ROOM_MESSAGE);
        }

        BigDecimal pending = total.subtract(paid).setScale(2, RoundingMode.HALF_UP);

        entity.setStudentName(dto.getStudentName().trim());
        entity.setRoomNumber(dto.getRoomNumber().trim().toUpperCase());
        entity.setAdmissionDate(dto.getAdmissionDate());
        entity.setFeesPaid(paid.setScale(2, RoundingMode.HALF_UP));
        entity.setPendingFees(pending);
    }

    private HostelStudentDTO toDto(HostelStudent e) {
        HostelStudentDTO dto = new HostelStudentDTO();
        dto.setStudentId(e.getStudentId());
        dto.setStudentName(e.getStudentName());
        dto.setRoomNumber(e.getRoomNumber());
        dto.setAdmissionDate(e.getAdmissionDate());
        dto.setFeesPaid(e.getFeesPaid());
        dto.setPendingFees(e.getPendingFees());
        dto.setTotalFees(e.getFeesPaid().add(e.getPendingFees()));
        return dto;
    }
}
