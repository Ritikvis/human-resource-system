package com.hrms.Repository;

import com.hrms.Entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {
    List<Attendance> findByEmployeeEmpId(Integer empId);

    List<Attendance> findByAttendanceDate(LocalDate date);

    java.util.Optional<Attendance> findByEmployeeEmpIdAndAttendanceDate(Integer empId, LocalDate date);
}
