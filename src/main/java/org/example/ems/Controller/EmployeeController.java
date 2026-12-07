package org.example.ems.Controller;

import jakarta.validation.Valid;
import org.example.ems.Entity.Employee;
import org.example.ems.Exception.EmployeeNotFoundException;
import org.example.ems.Repository.EmployeeRepository;
import org.example.ems.Service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import java.util.List;
import java.util.Optional;

@RestController
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @PostMapping("/api/addEmployee")
    public ResponseEntity<String> getEmployee(@Valid @RequestBody Employee employee) {

       boolean status = employeeService.createEmployee(employee);

       if(status){
           return new ResponseEntity<>("Employee created successfully", HttpStatus.OK);
       } else {
           return new ResponseEntity<>("Employee creation failed", HttpStatus.BAD_REQUEST);
       }

    }

    @DeleteMapping("/api/deleteEmployee/{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable Long id) {

        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
        return new ResponseEntity<>("Employee deleted successfully", HttpStatus.OK);

    }

    @GetMapping("/api/displayById/{id}")
    public Employee displayEmployeeById(@PathVariable Long id) {

        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id: " + id));

    }

    @GetMapping("/api/findAll")
    public List<Employee> getAllEmployee() {
        return  employeeRepository.findAll();
    }

    @PutMapping("/api/updateEmployee/{id}")
    public ResponseEntity<String> updateEmployee(@PathVariable Long id, @Valid @RequestBody Employee employee) {

        employee.setId(id);
        employeeService.updateEmployee(employee);
        return new ResponseEntity<>("Employee updated successfully", HttpStatus.OK);

    }

    @GetMapping("/api/employee/department/{department}")
    public ResponseEntity<List<Employee>> getEmployeeByDepartment(@PathVariable String department) {

        List<Employee> employees = requireNonEmpty(
                employeeService.getEmployeeDepartment(department),
                "No employees found in department: " + department
        );

        return new ResponseEntity<>(employees, HttpStatus.OK);

    }

    @GetMapping("/api/employee/name/{name}")
    public List<Employee> getEmployeeByName(@PathVariable String name) {

        return requireNonEmpty(
                employeeService.getEmployeeByName(name),
                "No employees found with name: " + name
        );

    }

    @GetMapping("/api/employee/email/{email}")
    public Employee getEmployeeByEmail(@PathVariable String email) {

        return employeeService.getEmployeeByEmail(email)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with email: " + email));

    }

    @GetMapping("/api/employee/phone/{phone}")
    public List<Employee> getEmployeeByPhone(@PathVariable String phone) {

        return requireNonEmpty(
                employeeService.GetEmployeeByPhone(phone),
                "No employees found with phone: " + phone
        );

    }

    @GetMapping("/api/employee/salary/{salary}")
    public List<Employee> getEmployeeBySalary(@PathVariable Double salary) {

        return requireNonEmpty(
                employeeService.GetEmployeeBySalary(salary),
                "No employees found with salary: " + salary
        );

    }

    @GetMapping("/api/employee/age/{age}")
    public List<Employee> getEmployeeByAge(@PathVariable int age) {

        return requireNonEmpty(
                employeeService.GetEmployeeByAge(age),
                "No employees found with age: " + age
        );

    }

    @GetMapping("/api/employee/designation/{designation}")
    public List<Employee> getEmployeeByDesignation(@PathVariable String designation) {

        return requireNonEmpty(
                employeeService.findEmployeeByDesignation(designation),
                "No employees found with designation: " + designation
        );

    }

    @GetMapping("/api/employee/gender/{gender}")
    public List<Employee> getEmployeeByGender(@PathVariable String gender) {

        return requireNonEmpty(
                employeeService.findEmployeeByGender(gender),
                "No employees found with gender: " + gender
        );
    }

    private List<Employee> requireNonEmpty(List<Employee> employees, String notFoundMessage) {
        if (employees == null || employees.isEmpty()) {
            throw new EmployeeNotFoundException(notFoundMessage);
        }
        return employees;
    }

}