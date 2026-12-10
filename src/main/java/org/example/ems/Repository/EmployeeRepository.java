
package org.example.ems.Repository;

import org.example.ems.Entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository
        extends JpaRepository<Employee, Long> {

    List<Employee> findByDepartment_NameIgnoreCase(String department);

    List<Employee> findByNameContainingIgnoreCase(String name);

    Optional<Employee> findByEmailIgnoreCase(String email);

    List<Employee> findByPhone(String phone);

    List<Employee> findBySalary(Double salary);

    List<Employee> findByAge(int age);

    List<Employee> findByDesignationIgnoreCase(String designation);

    List<Employee> findByGenderIgnoreCase(String gender);

    List<Employee> findByDepartment_Id(Long departmentId);

//    List<Employee> findByDepartment_Id(Long departmentId);
}