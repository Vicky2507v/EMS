package org.example.ems.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "employee_code_sequence")
public class EmployeeCodeSequence {
    @Id
    @Column(length = 32)
    private String sequenceName;

    @Column(nullable = false)
    private Long nextValue;

    public EmployeeCodeSequence() {}
    public EmployeeCodeSequence(String sequenceName, Long nextValue) { this.sequenceName = sequenceName; this.nextValue = nextValue; }
    public String getSequenceName() { return sequenceName; }
    public Long getNextValue() { return nextValue; }
    public void setNextValue(Long nextValue) { this.nextValue = nextValue; }
}
