package org.example.ems.Service;

import org.example.ems.Entity.Employee;
import org.springframework.data.domain.Page;

import java.awt.print.Pageable;
import java.util.List;
import java.util.Optional;

public interface EmployeeService {

    boolean createEmployee(Employee employee);
    boolean deleteEmployee(Employee employee);
    Optional<Employee> getEmployeeId(Employee employee);
    List<Employee> getAllEmployees();
    boolean updateEmployee(Employee employee);
    List<Employee> getEmployeeDepartment(String department);
    List<Employee> getEmployeeByName(String name);
    Optional<Employee> getEmployeeByEmail(String email);
    List<Employee> GetEmployeeByPhone(String phone);
    List<Employee> GetEmployeeBySalary(Double salary);
    List<Employee> GetEmployeeByAge(int age);
    List<Employee> findEmployeeByDesignation(String designation);
    List<Employee> findEmployeeByGender(String gender);

}