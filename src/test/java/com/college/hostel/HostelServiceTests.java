package com.college.hostel;

import com.college.hostel.dto.HostelStudentDTO;
import com.college.hostel.entity.HostelStudent;
import com.college.hostel.repository.HostelRepository;
import com.college.hostel.service.HostelServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

/** Unit tests (no database needed). */
class HostelServiceTests {

    private HostelStudentDTO sample(String total, String paid) {
        HostelStudentDTO d = new HostelStudentDTO();
        d.setStudentName("Ravi");
        d.setRoomNumber("A-101");
        d.setAdmissionDate(LocalDate.of(2025, 6, 1));
        d.setTotalFees(new BigDecimal(total));
        d.setFeesPaid(new BigDecimal(paid));
        return d;
    }

    @Test
    void pendingFeesIsTotalMinusPaid() {
        HostelRepository repo = Mockito.mock(HostelRepository.class);
        Mockito.when(repo.save(any(HostelStudent.class))).thenAnswer(i -> i.getArgument(0));
        HostelServiceImpl service = new HostelServiceImpl(repo);

        HostelStudentDTO out = service.addStudent(sample("50000.00", "20000.00"));
        assertEquals(new BigDecimal("30000.00"), out.getPendingFees());
    }

    @Test
    void paidMoreThanTotalIsRejected() {
        HostelServiceImpl service = new HostelServiceImpl(Mockito.mock(HostelRepository.class));
        assertThrows(IllegalArgumentException.class, () -> service.addStudent(sample("1000", "2000")));
    }
}
