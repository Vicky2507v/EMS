package org.example.ems.DTO;

import java.util.List;

public class DepartmentResponseDTO {

    private Long id;
    private String name;
    private String description;

    private List<EmployeeSummaryDTO> employees;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<EmployeeSummaryDTO> getEmployees() {
        return employees;
    }

    public void setEmployees(List<EmployeeSummaryDTO> employees) {
        this.employees = employees;
    }
}
