package org.example.ems.Service;

import org.example.ems.DTO.DepartmentResponseDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Entity.Department;

import java.util.List;
import java.util.Optional;

public interface DepartmentService {

    Department addDepartment(Department department);
    List<Department> getAllDepartments();
    Optional<Department> getDepartmentById(long id);
    Department deleteDepartment(long id);
    Department updateDepartment(long id, Department department);
//    List<EmployeeResponseDTO> getEmployeesByDepartmentId(Long departmentId);
    DepartmentResponseDTO getDepartmentWithEmployees(Long departmentId);
}
