package org.example.ems.Service;

import org.example.ems.Entity.Department;
import org.example.ems.Repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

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

}
