
package org.example.ems.Service;

import org.example.ems.DTO.EmployeeRequestDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Entity.Department;
import org.example.ems.Entity.Employee;
import org.example.ems.Exception.DepartmentNotFoundException;
import org.example.ems.Exception.DuplicateEmailException;
import org.example.ems.Exception.DuplicatePhoneException;
import org.example.ems.Exception.EmployeeNotFoundException;
import org.example.ems.Repository.DepartmentRepository;
import org.example.ems.Repository.EmployeeRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    // CONSTRUCTOR INJECTION
    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository) {

        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    // DTO TO ENTITY
    private Employee convertToEntity(EmployeeRequestDTO dto) {

        Employee employee = new Employee();

        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setPhone(dto.getPhone());
        employee.setSalary(dto.getSalary());
        employee.setAge(dto.getAge());
        employee.setDesignation(dto.getDesignation());
        employee.setGender(dto.getGender());

        Department department = departmentRepository
                .findById(dto.getDepartmentId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Department not found with ID: "
                                        + dto.getDepartmentId()
                        )
                );

        employee.setDepartment(department);

        return employee;
    }

    // ENTITY TO DTO
    private EmployeeResponseDTO convertToDTO(Employee employee) {

        EmployeeResponseDTO dto = new EmployeeResponseDTO();

        dto.setId(employee.getId());
        dto.setName(employee.getName());
        dto.setEmail(employee.getEmail());
        dto.setPhone(employee.getPhone());
        dto.setSalary(employee.getSalary());
        dto.setAge(employee.getAge());
        dto.setDesignation(employee.getDesignation());
        dto.setGender(employee.getGender());

        if (employee.getDepartment() != null) {

            dto.setDepartment(
                    employee.getDepartment().getName()
            );

            dto.setDepartmentId(
                    employee.getDepartment().getId()
            );

            dto.setDepartmentName(
                    employee.getDepartment().getName()
            );

            dto.setEmployeeCode(employee.getEmployeeCode());

            dto.setDepartmentId(
                    employee.getDepartment().getId()
            );

            dto.setDepartmentName(
                    employee.getDepartment().getName()
            );

            dto.setEmploymentStatus(
                    employee.getEmploymentStatus()
            );

            dto.setProfilePhotoUrl(
                    employee.getProfilePhotoUrl()
            );

            if (employee.getManager() != null) {
                dto.setManagerId(employee.getManager().getId());
                dto.setManagerName(employee.getManager().getName());
            }
        }

        return dto;
    }

    // CREATE EMPLOYEE
    @Override
    @Transactional
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO dto) {

        logger.info("Creating employee: {}", dto.getName());

        // CHECK DUPLICATE EMAIL
        if (employeeRepository
                .findByEmailIgnoreCase(dto.getEmail())
                .isPresent()) {

            throw new DuplicateEmailException(
                    "Employee email already exists: " + dto.getEmail()
            );
        }

        // CHECK DUPLICATE PHONE
        if (dto.getPhone() != null &&
                !employeeRepository.findByPhone(dto.getPhone()).isEmpty()) {

            throw new DuplicatePhoneException(
                    "Employee phone already exists: " + dto.getPhone()
            );
        }

        Employee employee = convertToEntity(dto);

        Employee savedEmployee =
                employeeRepository.save(employee);

        logger.info(
                "Employee created successfully. ID: {}",
                savedEmployee.getId()
        );

        return convertToDTO(savedEmployee);
    }

    // DELETE EMPLOYEE
    @Override
    @Transactional
    public boolean deleteEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with ID: " + id
                        )
                );

        employeeRepository.delete(employee);

        logger.info("Employee deleted successfully. ID: {}", id);

        return true;
    }

    // DISPLAY EMPLOYEE BY ID
    @Override
    public EmployeeResponseDTO getEmployeeId(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with ID: " + id
                        )
                );

        logger.info("Fetching employee with ID: {}", id);

        return convertToDTO(employee);
    }

    // DISPLAY ALL EMPLOYEES
    @Override
    public List<EmployeeResponseDTO> getAllEmployees() {

        logger.info("Fetching all employees");

        List<Employee> employees = employeeRepository.findAll();

        return employees.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // UPDATE EMPLOYEE
    @Override
    @Transactional
    public EmployeeResponseDTO updateEmployee(
            Long id, EmployeeRequestDTO dto) {

        logger.info("Updating employee ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with ID: " + id
                        ));

        // Check duplicate email
        employeeRepository.findByEmailIgnoreCase(dto.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateEmailException(
                            "Email already exists: " + dto.getEmail()
                    );
                });

        // Check duplicate phone
        if (dto.getPhone() != null) {

            boolean phoneExists =
                    employeeRepository.findByPhone(dto.getPhone())
                            .stream()
                            .anyMatch(existing ->
                                    !existing.getId().equals(id));

            if (phoneExists) {
                throw new DuplicatePhoneException(
                        "Phone already exists: " + dto.getPhone()
                );
            }
        }

        // Find department
        Department department = departmentRepository
                .findById(dto.getDepartmentId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Department not found with ID: "
                                        + dto.getDepartmentId()
                        ));

        // Update fields
        employee.setName(dto.getName());
        employee.setDepartment(department);
        employee.setEmail(dto.getEmail());
        employee.setPhone(dto.getPhone());
        employee.setSalary(dto.getSalary());
        employee.setAge(dto.getAge());
        employee.setDesignation(dto.getDesignation());
        employee.setGender(dto.getGender());

        Employee updated = employeeRepository.save(employee);

        logger.info("Employee updated successfully: {}", id);

        return convertToDTO(updated);
    }

    // GET EMPLOYEE BY DEPARTMENT
    @Override
    public List<EmployeeResponseDTO> getEmployeeDepartment(String department) {

        logger.info("Searching employees by department: {}", department);

        return employeeRepository
                .findByDepartment_NameIgnoreCase(department)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY NAME
    @Override
    public List<EmployeeResponseDTO> getEmployeeByName(String name) {

        logger.info("Searching employees by name: {}", name);

        return employeeRepository
                .findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY EMAIL
    @Override
    public EmployeeResponseDTO getEmployeeByEmail(String email) {

        logger.info("Searching employee by email: {}", email);

        Employee employee = employeeRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with email: " + email
                        )
                );

        return convertToDTO(employee);
    }

    // GET EMPLOYEE BY PHONE
    @Override
    public List<EmployeeResponseDTO> GetEmployeeByPhone(String phone) {

        logger.info("Searching employees by phone: {}", phone);

        return employeeRepository.findByPhone(phone)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY SALARY
    @Override
    public List<EmployeeResponseDTO> GetEmployeeBySalary(Double salary) {

        logger.info("Searching employees by salary: {}", salary);

        return employeeRepository.findBySalary(salary)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY AGE
    @Override
    public List<EmployeeResponseDTO> GetEmployeeByAge(int age) {

        logger.info("Searching employees by age: {}", age);

        return employeeRepository.findByAge(age)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY DESIGNATION
    @Override
    public List<EmployeeResponseDTO> findEmployeeByDesignation(
            String designation) {

        logger.info(
                "Searching employees by designation: {}",
                designation
        );

        return employeeRepository
                .findByDesignationIgnoreCase(designation)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY GENDER
    @Override
    public List<EmployeeResponseDTO> findEmployeeByGender(String gender) {

        logger.info("Searching employees by gender: {}", gender);

        return employeeRepository
                .findByGenderIgnoreCase(gender)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEES BY DEPARTMENT ID
    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesByDepartmentId(Long departmentId) {

        logger.info("Fetching employees for department ID: {}", departmentId);

        // Check whether department exists
        departmentRepository.findById(departmentId)
                .orElseThrow(() ->
                        new DepartmentNotFoundException("Department not found with ID: " + departmentId)
                );

        // Fetch employees belonging to this department
        List<Employee> employees =
                employeeRepository.findByDepartment_Id(departmentId);

        logger.info("Found {} employees in department ID: {}",
                employees.size(), departmentId);

        // Convert Employee entities into DTOs
        return employees.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}