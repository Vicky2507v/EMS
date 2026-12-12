package org.example.ems.Controller;

import jakarta.validation.Valid;
import org.example.ems.DTO.DepartmentResponseDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Entity.Department;
import org.example.ems.Repository.DepartmentRepository;
import org.example.ems.Service.DepartmentService;
import org.example.ems.Service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class DepartmentController {

    private final DepartmentService departmentService;
    private final DepartmentRepository departmentRepository;
    private final EmployeeService employeeService;

    public DepartmentController(DepartmentService departmentService,
                                DepartmentRepository departmentRepository,
                                EmployeeService employeeService) {
        this.departmentService = departmentService;
        this.departmentRepository = departmentRepository;
        this.employeeService = employeeService;
    }

    @PostMapping("/api/addDepartment")
    public ResponseEntity<Department> createDepartment(@Valid @RequestBody Department department) {
        Department savedDepartment = departmentService.addDepartment(department);
        return new ResponseEntity<>(savedDepartment, HttpStatus.CREATED);
    }

    @GetMapping({"/api/getAllDepartment", "/api/getAllDepartment/"})
    public ResponseEntity<List<Department>> getAllDepartments() {
        return ResponseEntity.ok(departmentService.getAllDepartments());
    }

    @GetMapping("/api/getDepartmentId/{id}")
    public Optional<Department> getDepartmentById(@PathVariable long id) {

        if(departmentRepository.existsById(id)) {
            return departmentService.getDepartmentById(id);
        }

        return Optional.empty();

    }

    @DeleteMapping({"/api/deleteDepartment/{id}", "/api/deleteDepartmentId/{id}"})
    public ResponseEntity<Void> deleteDepartment(@PathVariable long id) {
        if (!departmentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/api/updateDepartment/{id}")
    public ResponseEntity<Department> updateDepartment(@PathVariable long id, @Valid @RequestBody Department department) {

        if (departmentRepository.existsById(id)) {
            return ResponseEntity.ok(departmentService.updateDepartment(id, department));
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }

    // GET EMPLOYEES BY DEPARTMENT ID
    @GetMapping("/api/departments/{id}/employees")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesByDepartment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                employeeService.getEmployeesByDepartmentId(id)
        );
    }

    @GetMapping("/{id}/employees")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployeesByDepartmentId(@PathVariable Long id) {

        return ResponseEntity.ok(
                employeeService.getEmployeesByDepartmentId(id)
        );
    }

    @GetMapping("/api/departments/{id}")
    public ResponseEntity<DepartmentResponseDTO> getDepartmentWithEmployees(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                departmentService.getDepartmentWithEmployees(id)
        );
    }

}