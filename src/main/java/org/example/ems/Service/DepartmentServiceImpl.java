package org.example.ems.Service;

import org.example.ems.DTO.DepartmentResponseDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.DTO.EmployeeSummaryDTO;
import org.example.ems.Entity.Department;
import org.example.ems.Entity.Employee;
import org.example.ems.Exception.DepartmentNotFoundException;
import org.example.ems.Repository.DepartmentRepository;
import org.example.ems.Repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
//    private Process logger;

    private static final Logger logger =
            LoggerFactory.getLogger(DepartmentServiceImpl.class);

    public Department addDepartment(Department department) {

        return departmentRepository.save(department);

    }

    public List<Department> getAllDepartments() {

        return departmentRepository.findAll();

    }

    public Optional<Department> getDepartmentById(long id) {

        if(departmentRepository.existsById(id)) {
            return departmentRepository.findById(id);
        }

        return Optional.empty();
    }

    public Department deleteDepartment(long id) {
        return departmentRepository.findById(id).map(department -> {
            departmentRepository.delete(department);
            return department;
        }).orElse(null);
    }

    public Department updateDepartment(long id, Department department) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found with id: " + id));
        existing.setName(department.getName());
        existing.setDescription(department.getDescription());
        return departmentRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponseDTO getDepartmentWithEmployees(Long departmentId) {

        logger.info("Fetching department with employees: {}", departmentId);

        // Find department
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() ->
                        new DepartmentNotFoundException(
                                "Department not found with ID: " + departmentId
                        )
                );

        // Convert Department entity into DTO
        DepartmentResponseDTO dto = new DepartmentResponseDTO();

        dto.setId(department.getId());
        dto.setName(department.getName());
        dto.setDescription(department.getDescription());

        // Convert employees into EmployeeSummaryDTO
        List<EmployeeSummaryDTO> employeeList =
                department.getEmployees() == null
                        ? new ArrayList<>()
                        : department.getEmployees().stream()
                          .map(employee -> {

                              EmployeeSummaryDTO employeeDTO =
                              new EmployeeSummaryDTO();

                              employeeDTO.setId(employee.getId());
                              employeeDTO.setName(employee.getName());
                              employeeDTO.setDesignation(employee.getDesignation());
                              employeeDTO.setEmail(employee.getEmail());

                              return employeeDTO;
                          })
                          .collect(Collectors.toList());

        dto.setEmployees(employeeList);

        logger.info("Department fetched successfully: {}", departmentId);

        return dto;
    }

}