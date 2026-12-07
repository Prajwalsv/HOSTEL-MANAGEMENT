package com.college.hostel.controller;

import com.college.hostel.dto.HostelStudentDTO;
import com.college.hostel.service.HostelService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/hostelstudents")
public class HostelController {

    private final HostelService service;

    public HostelController(HostelService service) {
        this.service = service;
    }

    // StudentAdd - POST - 201
    @PostMapping
    public ResponseEntity<HostelStudentDTO> add(@Valid @RequestBody HostelStudentDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addStudent(dto));
    }

    // StudentDisplay - GET - 200
    @GetMapping
    public ResponseEntity<List<HostelStudentDTO>> getAll() {
        return ResponseEntity.ok(service.getAllStudents());
    }

    // StudentGetById - GET - 200
    @GetMapping("/{id}")
    public ResponseEntity<HostelStudentDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getStudentById(id));
    }

    // StudentUpdate - PUT - 200
    @PutMapping("/{id}")
    public ResponseEntity<HostelStudentDTO> update(@PathVariable Integer id,
                                                   @Valid @RequestBody HostelStudentDTO dto) {
        return ResponseEntity.ok(service.updateStudent(id, dto));
    }

    // StudentDelete - DELETE - 204
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    // Rep: Pending - GET - 200
    @GetMapping("/reports/pendingfees")
    public ResponseEntity<List<HostelStudentDTO>> pendingFees() {
        return ResponseEntity.ok(service.getStudentsWithPendingFees());
    }

    // Rep: Room - GET - 200
    @GetMapping("/reports/room")
    public ResponseEntity<List<HostelStudentDTO>> byRoom(@RequestParam("roomNo") String roomNo) {
        return ResponseEntity.ok(service.getStudentsByRoom(roomNo));
    }

    // Rep: DateRange - GET - 200
    @GetMapping("/reports/admissions")
    public ResponseEntity<List<HostelStudentDTO>> admissions(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(service.getAdmissionsBetween(start, end));
    }
}
