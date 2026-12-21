package org.example.ems.Repository;

import org.example.ems.Entity.UserAccount;
import org.example.ems.Entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"employee", "employee.department"})
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    Optional<UserAccount> findByEmployee_Id(Long employeeId);
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"employee", "employee.department"})
    Optional<UserAccount> findWithEmployeeById(Long id);
    List<UserAccount> findAllByOrderByCreatedAtDesc();
    List<UserAccount> findByRoleAndEnabledTrue(UserRole role);
}
