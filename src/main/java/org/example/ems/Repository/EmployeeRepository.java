
package org.example.ems.Repository;

import org.example.ems.Entity.Employee;
import org.example.ems.Entity.EmploymentStatus;
import org.example.ems.Entity.EmploymentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

@Repository
public interface EmployeeRepository
        extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    List<Employee> findByDepartment_NameIgnoreCase(String department);

    List<Employee> findByNameContainingIgnoreCase(String name);

    Optional<Employee> findByEmailIgnoreCase(String email);

    List<Employee> findByPhone(String phone);

    List<Employee> findBySalary(BigDecimal salary);

    List<Employee> findByAge(int age);

    List<Employee> findByDesignationIgnoreCase(String designation);

    List<Employee> findByGenderIgnoreCase(String gender);

    List<Employee> findByDepartment_Id(Long departmentId);

    // Employee Code
    Optional<Employee> findByEmployeeCode(String employeeCode);

    boolean existsByEmployeeCode(String employeeCode);

    // Reporting Manager
    List<Employee> findByManager_Id(Long managerId);
    List<Employee> findByManager_IdAndDepartment_Id(Long managerId, Long departmentId);

    // Employment Status
    List<Employee> findByEmploymentStatus(EmploymentStatus employmentStatus);
    long countByEmploymentStatus(EmploymentStatus employmentStatus);

    // Employment Type
    List<Employee> findByEmploymentType(EmploymentType employmentType);

    // Joining Date
    List<Employee> findByJoiningDateBetween(LocalDate startDate, LocalDate endDate);

    // Department and status
    List<Employee> findByDepartment_IdAndEmploymentStatus(Long departmentId, EmploymentStatus employmentStatus);

}
