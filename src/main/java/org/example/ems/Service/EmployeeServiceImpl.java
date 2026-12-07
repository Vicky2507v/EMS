package org.example.ems.Service;

import org.example.ems.Entity.Employee;
import org.example.ems.Exception.DuplicateEmailException;
import org.example.ems.Exception.DuplicatePhoneException;
import org.example.ems.Exception.EmployeeNotFoundException;
import org.example.ems.Repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    public boolean createEmployee(Employee employee) {
            if(employee.getName() == null || employee.getDepartment() == null ||
                    employee.getEmail() == null || employee.getName().isEmpty() || employee.getDepartment().isEmpty() || employee.getEmail().isEmpty()) {
                return false;
            }
            if (employeeRepository.findEmployeeByEmail(employee.getEmail()).isPresent()) {
                throw new DuplicateEmailException("Employee with email '" + employee.getEmail() + "' already exists");
            }
            if (employee.getPhone() != null && !employeeRepository.findEmployeeByPhone(employee.getPhone()).isEmpty()) {
                throw new DuplicatePhoneException("Employee with phone '" + employee.getPhone() + "' already exists");
            }
            employeeRepository.save(employee);
            return true;
   }

    public boolean deleteEmployee(Employee employee) {

        if(employeeRepository.existsById(employee.getId())) {
            employeeRepository.deleteById(employee.getId());
            return true;
        } else {
            return false;
        }

    }

    public Optional<Employee> getEmployeeId(Employee employee) {

        if(employeeRepository.existsById(employee.getId())) {
            return employeeRepository.findById(employee.getId());
        } else {
            return Optional.empty();
        }
    }

    public List<Employee> getAllEmployees() {

        return employeeRepository.findAll();

    }

    public boolean updateEmployee(Employee employee) {

        if (!employeeRepository.existsById(employee.getId())) {
            throw new EmployeeNotFoundException("Employee not found with id: " + employee.getId());
        }

        employeeRepository.findEmployeeByEmail(employee.getEmail())
                .filter(existing -> !existing.getId().equals(employee.getId()))
                .ifPresent(existing -> {
                    throw new DuplicateEmailException("Employee with email '" + employee.getEmail() + "' already exists");
                });

        if (employee.getPhone() != null) {
            boolean phoneInUseByOther = employeeRepository.findEmployeeByPhone(employee.getPhone()).stream()
                    .anyMatch(existing -> !existing.getId().equals(employee.getId()));
            if (phoneInUseByOther) {
                throw new DuplicatePhoneException("Employee with phone '" + employee.getPhone() + "' already exists");
            }
        }

        employeeRepository.save(employee);
        return true;

    }

    public List<Employee> getEmployeeDepartment(String department) {

        return employeeRepository.findByDepartment(department);

    }

    public List<Employee> getEmployeeByName(String name) {

        return employeeRepository.findEmployeeByName(name);

    }

    public Optional<Employee> getEmployeeByEmail(String email) {

        return employeeRepository.findEmployeeByEmail(email);

    }

    public List<Employee> GetEmployeeByPhone(String phone) {
        return employeeRepository.findEmployeeByPhone(phone);
    }

    public List<Employee> GetEmployeeBySalary(Double salary) {
        return employeeRepository.findEmployeeBySalary(salary);
    }

    public List<Employee> GetEmployeeByAge(int age) {
        return employeeRepository.findEmployeeByAge(age);
    }

    public List<Employee> findEmployeeByDesignation(String designation) {
        return employeeRepository.findEmployeeByDesignation(designation);
    }

    public List<Employee> findEmployeeByGender(String gender) {
        return employeeRepository.findEmployeeByGender(gender);
    }

}