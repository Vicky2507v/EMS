
package org.example.ems.Service;

import java.util.List;

import org.example.ems.DTO.EmployeeRequestDTO;
import org.example.ems.DTO.EmployeeResponseDTO;

public interface EmployeeService {

    EmployeeResponseDTO createEmployee(EmployeeRequestDTO employee);

    boolean deleteEmployee(Long id);

    EmployeeResponseDTO getEmployeeId(Long id);

    List<EmployeeResponseDTO> getAllEmployees();

    EmployeeResponseDTO updateEmployee(
            Long id, EmployeeRequestDTO employee);

    List<EmployeeResponseDTO> getEmployeeDepartment(String department);

    List<EmployeeResponseDTO> getEmployeeByName(String name);

    EmployeeResponseDTO getEmployeeByEmail(String email);

    List<EmployeeResponseDTO> GetEmployeeByPhone(String phone);

    List<EmployeeResponseDTO> GetEmployeeBySalary(Double salary);

    List<EmployeeResponseDTO> GetEmployeeByAge(int age);

    List<EmployeeResponseDTO> findEmployeeByDesignation(String designation);

    List<EmployeeResponseDTO> findEmployeeByGender(String gender);

    List<EmployeeResponseDTO> getEmployeesByDepartmentId(Long departmentId);
}