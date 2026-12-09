
package org.example.ems.Service;

import org.example.ems.DTO.EmployeeRequestDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Entity.Department;
import org.example.ems.Entity.Employee;
import org.example.ems.Exception.DuplicateEmailException;
import org.example.ems.Exception.DuplicatePhoneException;
import org.example.ems.Exception.EmployeeNotFoundException;
import org.example.ems.Repository.DepartmentRepository;
import org.example.ems.Repository.EmployeeRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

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

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Department not found with id: " + dto.getDepartmentId()));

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

        dto.setDepartmentId(employee.getDepartment().getId());
        dto.setDepartmentName(employee.getDepartment().getName());

        return dto;
    }

    // CREATE EMPLOYEE
    @Override
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO dto) {

        if (employeeRepository.findEmployeeByEmail(dto.getEmail()).isPresent()) {
            throw new DuplicateEmailException(
                    "Employee with email '" + dto.getEmail() + "' already exists"
            );
        }

        if (dto.getPhone() != null &&
                !employeeRepository.findEmployeeByPhone(dto.getPhone()).isEmpty()) {

            throw new DuplicatePhoneException(
                    "Employee with phone '" + dto.getPhone() + "' already exists"
            );
        }

        Employee employee = convertToEntity(dto);
        logger.info("Creating new employee: {}", dto.getName());

        Employee savedEmployee = employeeRepository.save(employee);

        logger.info("Employee created successfully with ID: {}", savedEmployee.getId());

        return convertToDTO(savedEmployee);
    }

    // DELETE EMPLOYEE
    @Override
    public boolean deleteEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id: " + id
                        )
                );


        logger.info("Deleting employee: {}", employee.getName());

        employeeRepository.delete(employee);

        logger.info("Employee deleted successfully with ID: {}", employee.getId());

        return true;
    }

    // GET EMPLOYEE BY ID
    @Override
    public EmployeeResponseDTO getEmployeeId(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id: " + id
                        )
                );
        logger.info("Getting employee: {}", employee.getName());

        return convertToDTO(employee);

    }

    // GET ALL EMPLOYEES
    @Override
    public List<EmployeeResponseDTO> getAllEmployees() {

        logger.info("Getting all employees: {}",  employeeRepository.findAll());

        return employeeRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

    }

    // UPDATE EMPLOYEE
    @Override
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO dto) {

        logger.info("Updating employee: {}", id);

        // 1. Check whether employee exists
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id: " + id
                        )
                );

        // 2. Check duplicate email
        employeeRepository.findEmployeeByEmail(dto.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    logger.warn("Duplicate email detected: {}", dto.getEmail());

                    throw new DuplicateEmailException(
                            "Employee with email '" + dto.getEmail()
                                    + "' already exists"
                    );
                });

        // 3. Check duplicate phone
        if (dto.getPhone() != null) {

            boolean phoneInUseByOther =
                    employeeRepository.findEmployeeByPhone(dto.getPhone())
                            .stream()
                            .anyMatch(existing ->
                                    !existing.getId().equals(id)
                            );

            if (phoneInUseByOther) {

                logger.warn("Duplicate phone detected");

                throw new DuplicatePhoneException(
                        "Employee with phone '" + dto.getPhone()
                                + "' already exists"
                );
            }
        }

        // 4. Check whether department exists
        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Department not found with id: " + dto.getDepartmentId()));

        // 5. Update employee details
        employee.setName(dto.getName());
        employee.setDepartment(department);
        employee.setEmail(dto.getEmail());
        employee.setPhone(dto.getPhone());
        employee.setSalary(dto.getSalary());
        employee.setAge(dto.getAge());
        employee.setDesignation(dto.getDesignation());
        employee.setGender(dto.getGender());

        // 6. Save updated employee
        Employee updatedEmployee = employeeRepository.save(employee);

        logger.info("Employee updated successfully: {}", id);

        // 7. Return response DTO
        return convertToDTO(updatedEmployee);
    }

    // GET EMPLOYEE BY DEPARTMENT
    @Override
    public List<EmployeeResponseDTO> getEmployeeDepartment(String department) {

        logger.info("Getting employee department: {}", department);

        return employeeRepository.findByDepartment_Name(department)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

    }

    // GET EMPLOYEE BY NAME
    @Override
    public List<EmployeeResponseDTO> getEmployeeByName(String name) {

        logger.info("Getting employee by name: {}", name);

        return employeeRepository.findEmployeeByName(name)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY EMAIL
    @Override
    public EmployeeResponseDTO getEmployeeByEmail(String email) {

        logger.info("Getting employee by email: {}", email);

        Employee employee = employeeRepository.findEmployeeByEmail(email)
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

        logger.info("Getting employee by phone: {}", phone);

        return employeeRepository.findEmployeeByPhone(phone)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY SALARY
    @Override
    public List<EmployeeResponseDTO> GetEmployeeBySalary(Double salary) {

        logger.info("Getting employee by salary: {}", salary);

        return employeeRepository.findEmployeeBySalary(salary)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY AGE
    @Override
    public List<EmployeeResponseDTO> GetEmployeeByAge(int age) {

        logger.info("Getting employee by age: {}", age);

        return employeeRepository.findEmployeeByAge(age)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY DESIGNATION
    @Override
    public List<EmployeeResponseDTO> findEmployeeByDesignation(
            String designation) {

        logger.info("Getting employee by designation: {}", designation);

        return employeeRepository.findEmployeeByDesignation(designation)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY GENDER
    @Override
    public List<EmployeeResponseDTO> findEmployeeByGender(String gender) {

        logger.info("Getting employee by gender: {}", gender);

        return employeeRepository.findEmployeeByGender(gender)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<EmployeeResponseDTO> getEmployeesByDepartmentId(Long departmentId) {
        // First check whether department exists
        departmentRepository.findById(departmentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Department not found with id: " + departmentId));

        // Find all employees belonging to this department
        List<Employee> employees =
                employeeRepository.findByDepartment_Id(departmentId);

        return employees.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

}
