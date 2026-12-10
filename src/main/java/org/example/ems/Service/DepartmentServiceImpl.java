package org.example.ems.Service;

import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Entity.Department;
import org.example.ems.Entity.Employee;
import org.example.ems.Repository.DepartmentRepository;
import org.example.ems.Repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private EmployeeRepository employeeRepository;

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
    public List<EmployeeResponseDTO> getEmployeesByDepartmentId(Long departmentId) {

        departmentRepository.findById(departmentId).orElseThrow(() -> new IllegalArgumentException("Department not found with id: " + departmentId));

        List<Employee> list = employeeRepository.findByDepartment_Id(departmentId);

        return list.stream().collect(Collectors.toList());
    }

//    @Override
//    public List<EmployeeResponseDTO> getEmployeesByDepartmentId(Long departmentId) {
//
//        logger.info("Fetching employees for department ID: {}", departmentId);
//
//        // Check whether department exists
//        departmentRepository.findById(departmentId)
//                .orElseThrow(() ->
//                        new DepartmentNotFoundException(
//                                "Department not found with ID: " + departmentId
//                        )
//                );
//
//        // Fetch employees belonging to this department
//        List<Employee> employees =
//                employeeRepository.findByDepartment_Id(departmentId);
//
//        // Convert Employee entities into DTOs
//        return employees.stream()
//                .map(this::convertToDTO)
//                .collect(Collectors.toList());
//    }

}