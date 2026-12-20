package org.example.ems.Repository;

import org.example.ems.Entity.EmployeeHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeHistoryRepository extends JpaRepository<EmployeeHistory, Long> {
    List<EmployeeHistory> findByEmployee_IdOrderByChangedAtDescIdDesc(Long employeeId);
}
