package org.example.ems.Repository;

import jakarta.persistence.LockModeType;
import org.example.ems.Entity.EmployeeCodeSequence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.QueryHints;
import jakarta.persistence.QueryHint;
import java.util.Optional;

public interface EmployeeCodeSequenceRepository extends JpaRepository<EmployeeCodeSequence, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    Optional<EmployeeCodeSequence> findBySequenceName(String sequenceName);
}
