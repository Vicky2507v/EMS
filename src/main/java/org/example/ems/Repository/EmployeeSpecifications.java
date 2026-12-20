package org.example.ems.Repository;

import org.example.ems.DTO.EmployeeFilterDTO;
import org.example.ems.Entity.Employee;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public final class EmployeeSpecifications {
    private EmployeeSpecifications() {}

    public static Specification<Employee> matching(EmployeeFilterDTO filter) {
        return (root, query, cb) -> {
            List<Predicate> terms = new ArrayList<>();
            if (filter.getName() != null && !filter.getName().isBlank())
                terms.add(cb.like(cb.lower(root.get("name")), "%" + filter.getName().trim().toLowerCase() + "%"));
            if (filter.getEmployeeCode() != null && !filter.getEmployeeCode().isBlank())
                terms.add(cb.like(cb.lower(root.get("employeeCode")), "%" + filter.getEmployeeCode().trim().toLowerCase() + "%"));
            if (filter.getDepartmentId() != null) terms.add(cb.equal(root.get("department").get("id"), filter.getDepartmentId()));
            if (filter.getDesignation() != null && !filter.getDesignation().isBlank())
                terms.add(cb.like(cb.lower(root.get("designation")), "%" + filter.getDesignation().trim().toLowerCase() + "%"));
            if (filter.getStatus() != null) terms.add(cb.equal(root.get("employmentStatus"), filter.getStatus()));
            if (filter.getEmploymentType() != null) terms.add(cb.equal(root.get("employmentType"), filter.getEmploymentType()));
            if (filter.getJoiningDateFrom() != null) terms.add(cb.greaterThanOrEqualTo(root.get("joiningDate"), filter.getJoiningDateFrom()));
            if (filter.getJoiningDateTo() != null) terms.add(cb.lessThanOrEqualTo(root.get("joiningDate"), filter.getJoiningDateTo()));
            if (filter.getManagerId() != null) terms.add(cb.equal(root.get("manager").get("id"), filter.getManagerId()));
            return cb.and(terms.toArray(Predicate[]::new));
        };
    }
}
