
package org.example.ems.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.example.ems.DTO.EmployeeRequestDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Exception.EmployeeNotFoundException;
import org.example.ems.Service.EmployeeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Employee Management",
        description = "APIs for managing employee records"
)
@RestController
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }
    @Operation(
            summary = "Add Employee",
            description = "Create a new employee record"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201",
                    description = "Employee created successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid employee details"),
            @ApiResponse(responseCode = "409",
                    description = "Duplicate email or phone")
    })
    // 1. CREATE EMPLOYEE
    @PostMapping("/api/addEmployee")
    public ResponseEntity<EmployeeResponseDTO> createEmployee(
            @Valid @RequestBody EmployeeRequestDTO employee) {

        EmployeeResponseDTO response =
                employeeService.createEmployee(employee);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. DELETE EMPLOYEE
    @Operation(
            summary = "Delete Employee",
            description = "Delete an employee using employee ID"
    )
    @DeleteMapping("/api/deleteEmployee/{id}")
    public ResponseEntity<String> deleteEmployee(
            @PathVariable Long id) {

        employeeService.deleteEmployee(id);

        return new ResponseEntity<>(
                "Employee deleted successfully",
                HttpStatus.OK
        );
    }

    // 3. DISPLAY EMPLOYEE BY ID
    @Operation(
            summary = "Get Employee By ID",
            description = "Retrieve employee details using employee ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Employee found successfully"),
            @ApiResponse(responseCode = "404",
                    description = "Employee not found")
    })
    @GetMapping("/api/displayById/{id}")
    public ResponseEntity<EmployeeResponseDTO> displayEmployeeById(
            @PathVariable Long id) {

        EmployeeResponseDTO employee =
                employeeService.getEmployeeId(id);

        return ResponseEntity.ok(employee);
    }

    // 4. GET ALL EMPLOYEES
    @Operation(
            summary = "Display all Employee",
            description = "Retrieve all employee records"
    )
    @GetMapping("/api/findAll")
    public ResponseEntity<List<EmployeeResponseDTO>> getAllEmployee() {

        List<EmployeeResponseDTO> employees =
                employeeService.getAllEmployees();

        return ResponseEntity.ok(employees);
    }

    // 5. UPDATE EMPLOYEE
    @Operation(
            summary = "Update Employee",
            description = "Update existing employee details"
    )
    @PutMapping("/api/updateEmployee/{id}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDTO employee) {

        EmployeeResponseDTO updatedEmployee =
                employeeService.updateEmployee(id, employee);

        return ResponseEntity.ok(updatedEmployee);
    }

    // 6. GET EMPLOYEE BY DEPARTMENT
    @Operation(
            summary = "Get Employees By Department",
            description = "Find employees by department"
    )
    @GetMapping("/api/employee/department/{department}")
    public ResponseEntity<List<EmployeeResponseDTO>>
    getEmployeeByDepartment(@PathVariable String department) {

        List<EmployeeResponseDTO> employees = requireNonEmpty(
                employeeService.getEmployeeDepartment(department),
                "No employees found in department: " + department
        );

        return ResponseEntity.ok(employees);
    }

    // 7. GET EMPLOYEE BY NAME
    @GetMapping("/api/employee/name/{name}")
    @Operation(
            summary = "Get Employee By Name",
            description = "Search employees by name"
    )
    public ResponseEntity<List<EmployeeResponseDTO>>
    getEmployeeByName(@PathVariable String name) {

        List<EmployeeResponseDTO> employees = requireNonEmpty(
                employeeService.getEmployeeByName(name),
                "No employees found with name: " + name
        );

        return ResponseEntity.ok(employees);
    }

    // 8. GET EMPLOYEE BY EMAIL
    @GetMapping("/api/employee/email/{email}")
    @Operation(
            summary = "Get Employee By Email",
            description = "Find employee using email"
    )
    public ResponseEntity<EmployeeResponseDTO>
    getEmployeeByEmail(@PathVariable String email) {

        EmployeeResponseDTO employee =
                employeeService.getEmployeeByEmail(email);

        return ResponseEntity.ok(employee);
    }

    // 9. GET EMPLOYEE BY PHONE
    @GetMapping("/api/employee/phone/{phone}")
    @Operation(
            summary = "Get Employee By Phone",
            description = "Find employees using phone"
    )
    public ResponseEntity<List<EmployeeResponseDTO>>
    getEmployeeByPhone(@PathVariable String phone) {

        List<EmployeeResponseDTO> employees = requireNonEmpty(
                employeeService.GetEmployeeByPhone(phone),
                "No employees found with phone: " + phone
        );

        return ResponseEntity.ok(employees);
    }

    // 10. GET EMPLOYEE BY SALARY
    @GetMapping("/api/employee/salary/{salary}")
    @Operation(
            summary = "Get Employee By Salary",
            description = "Find employees using salary"
    )
    public ResponseEntity<List<EmployeeResponseDTO>>
    getEmployeeBySalary(@PathVariable Double salary) {

        List<EmployeeResponseDTO> employees = requireNonEmpty(
                employeeService.GetEmployeeBySalary(salary),
                "No employees found with salary: " + salary
        );

        return ResponseEntity.ok(employees);
    }

    // 11. GET EMPLOYEE BY AGE
    @GetMapping("/api/employee/age/{age}")
    @Operation(
            summary = "Get Employee By Age",
            description = "Find employees using age"
    )
    public ResponseEntity<List<EmployeeResponseDTO>>
    getEmployeeByAge(@PathVariable int age) {

        List<EmployeeResponseDTO> employees = requireNonEmpty(
                employeeService.GetEmployeeByAge(age),
                "No employees found with age: " + age
        );

        return ResponseEntity.ok(employees);
    }

    // 12. GET EMPLOYEE BY DESIGNATION
    @GetMapping("/api/employee/designation/{designation}")
    @Operation(
            summary = "Get Employee By Designation",
            description = "Find employees by designation"
    )
    public ResponseEntity<List<EmployeeResponseDTO>>
    getEmployeeByDesignation(@PathVariable String designation) {

        List<EmployeeResponseDTO> employees = requireNonEmpty(
                employeeService.findEmployeeByDesignation(designation),
                "No employees found with designation: " + designation
        );

        return ResponseEntity.ok(employees);
    }

    // 13. GET EMPLOYEE BY GENDER
    @GetMapping("/api/employee/gender/{gender}")
    @Operation(
            summary = "Get Employee By Gender",
            description = "Find employees by gender"
    )
    public ResponseEntity<List<EmployeeResponseDTO>>
    getEmployeeByGender(@PathVariable String gender) {

        List<EmployeeResponseDTO> employees = requireNonEmpty(
                employeeService.findEmployeeByGender(gender),
                "No employees found with gender: " + gender
        );

        return ResponseEntity.ok(employees);
    }

    // CHECK EMPTY LIST
    private List<EmployeeResponseDTO> requireNonEmpty(
            List<EmployeeResponseDTO> employees,
            String notFoundMessage) {

        if (employees == null || employees.isEmpty()) {
            throw new EmployeeNotFoundException(notFoundMessage);
        }

        return employees;
    }
}
