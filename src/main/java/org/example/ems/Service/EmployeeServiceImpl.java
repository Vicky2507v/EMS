
package org.example.ems.Service;

import org.example.ems.DTO.EmployeeRequestDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Entity.Employee;
import org.example.ems.Exception.DuplicateEmailException;
import org.example.ems.Exception.DuplicatePhoneException;
import org.example.ems.Exception.EmployeeNotFoundException;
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

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // DTO TO ENTITY
    private Employee convertToEntity(EmployeeRequestDTO dto) {

        Employee employee = new Employee();

        employee.setName(dto.getName());
        employee.setDepartment(dto.getDepartment());
        employee.setEmail(dto.getEmail());
        employee.setPhone(dto.getPhone());
        employee.setSalary(dto.getSalary());
        employee.setAge(dto.getAge());
        employee.setDesignation(dto.getDesignation());
        employee.setGender(dto.getGender());

        return employee;
    }

    // ENTITY TO DTO
    private EmployeeResponseDTO convertToDTO(Employee employee) {

        EmployeeResponseDTO dto = new EmployeeResponseDTO();

        dto.setId(employee.getId());
        dto.setName(employee.getName());
        dto.setDepartment(employee.getDepartment());
        dto.setEmail(employee.getEmail());
        dto.setPhone(employee.getPhone());
        dto.setSalary(employee.getSalary());
        dto.setAge(employee.getAge());
        dto.setDesignation(employee.getDesignation());
        dto.setGender(employee.getGender());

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

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id: " + id
                        )
                );

        // Check duplicate email
        employeeRepository.findEmployeeByEmail(dto.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateEmailException(
                            "Employee with email '" + dto.getEmail() + "' already exists"
                    );
                });

        // Check duplicate phone
        if (dto.getPhone() != null) {

            boolean phoneInUseByOther =
                    employeeRepository.findEmployeeByPhone(dto.getPhone())
                            .stream()
                            .anyMatch(existing ->
                                    !existing.getId().equals(id));

            if (phoneInUseByOther) {
                throw new DuplicatePhoneException(
                        "Employee with phone '" + dto.getPhone() + "' already exists"
                );
            }
        }

        employee.setName(dto.getName());
        employee.setDepartment(dto.getDepartment());
        employee.setEmail(dto.getEmail());
        employee.setPhone(dto.getPhone());
        employee.setSalary(dto.getSalary());
        employee.setAge(dto.getAge());
        employee.setDesignation(dto.getDesignation());
        employee.setGender(dto.getGender());

        Employee updatedEmployee = employeeRepository.save(employee);

        return convertToDTO(updatedEmployee);
    }

    // GET EMPLOYEE BY DEPARTMENT
    @Override
    public List<EmployeeResponseDTO> getEmployeeDepartment(String department) {

        logger.info("Getting employee department: {}", department);

        return employeeRepository.findByDepartment(department)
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
}