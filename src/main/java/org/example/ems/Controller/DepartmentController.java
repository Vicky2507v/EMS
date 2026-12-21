package org.example.ems.Controller;

import jakarta.validation.Valid;
import org.example.ems.DTO.DepartmentResponseDTO;
import org.example.ems.DTO.DepartmentRequestDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Entity.Department;
import org.example.ems.Repository.DepartmentRepository;
import org.example.ems.Service.DepartmentService;
import org.example.ems.Service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@PreAuthorize("hasRole('HR_ADMIN')")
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
    public ResponseEntity<DepartmentResponseDTO> createDepartment(@Valid @RequestBody DepartmentRequestDTO request) {
        Department department = new Department(); department.setName(request.getName()); department.setDescription(request.getDescription());
        return new ResponseEntity<>(toDto(departmentService.addDepartment(department)), HttpStatus.CREATED);
    }

    @GetMapping({"/api/getAllDepartment", "/api/getAllDepartment/"})
    public ResponseEntity<List<DepartmentResponseDTO>> getAllDepartments() {
        return ResponseEntity.ok(departmentService.getAllDepartments().stream().map(this::toDto).toList());
    }

    @GetMapping("/api/getDepartmentId/{id}")
    public ResponseEntity<DepartmentResponseDTO> getDepartmentById(@PathVariable long id) {
        return departmentService.getDepartmentById(id).map(department -> ResponseEntity.ok(toDto(department)))
                .orElseGet(() -> ResponseEntity.notFound().build());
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
    public ResponseEntity<DepartmentResponseDTO> updateDepartment(@PathVariable long id, @Valid @RequestBody DepartmentRequestDTO request) {
        Department department = new Department(); department.setName(request.getName()); department.setDescription(request.getDescription());
        return ResponseEntity.ok(toDto(departmentService.updateDepartment(id, department)));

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

    private DepartmentResponseDTO toDto(Department department) {
        DepartmentResponseDTO dto = new DepartmentResponseDTO(); dto.setId(department.getId());
        dto.setName(department.getName()); dto.setDescription(department.getDescription());
        return dto;
    }

}
