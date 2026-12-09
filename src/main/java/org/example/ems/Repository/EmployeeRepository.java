package org.example.ems.Repository;

import org.example.ems.Entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByDepartment_Name(String department);
    List<Employee> findEmployeeByName(String name);
    Optional<Employee> findEmployeeByEmail(String email);
    List<Employee> findEmployeeByPhone(String phone);
    List<Employee> findEmployeeBySalary(Double salary);
    List<Employee> findEmployeeByAge(int age);
    List<Employee> findEmployeeByDesignation(String designation);
    List<Employee> findEmployeeByGender(String gender);
    List<Employee> findByDepartment_Id(Long departmentId);
}
