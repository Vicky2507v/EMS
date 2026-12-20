package org.example.ems;

import org.example.ems.Entity.Employee;
import org.example.ems.Entity.EmployeeCodeSequence;
import org.example.ems.Entity.EmploymentStatus;
import org.example.ems.Exception.EmployeeNotFoundException;
import org.example.ems.Repository.DepartmentRepository;
import org.example.ems.Repository.EmployeeCodeSequenceRepository;
import org.example.ems.Repository.EmployeeHistoryRepository;
import org.example.ems.Repository.EmployeeRepository;
import org.example.ems.Service.CloudinaryService;
import org.example.ems.Service.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {
    @Mock EmployeeRepository employeeRepository;
    @Mock DepartmentRepository departmentRepository;
    @Mock EmployeeHistoryRepository historyRepository;
    @Mock EmployeeCodeSequenceRepository sequenceRepository;
    @Mock CloudinaryService cloudinaryService;
    private EmployeeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new EmployeeServiceImpl(employeeRepository, departmentRepository, historyRepository,
                sequenceRepository, cloudinaryService);
    }

    @Test
    void generatesEmployeeCodeFromLockedSequence() {
        EmployeeCodeSequence sequence = new EmployeeCodeSequence("employee", 42L);
        when(sequenceRepository.findBySequenceName("employee")).thenReturn(Optional.of(sequence));
        when(sequenceRepository.save(sequence)).thenReturn(sequence);

        assertEquals("EMP-0042", service.generateEmployeeCode());
        assertEquals(43L, sequence.getNextValue());
        verify(sequenceRepository).save(sequence);
    }

    @Test
    void rejectsManagerAssignmentThatWouldCreateCycle() {
        Employee employee = employee(1L);
        Employee manager = employee(2L);
        manager.setManager(employee);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.findById(2L)).thenReturn(Optional.of(manager));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.assignManager(1L, 2L));

        assertTrue(error.getMessage().contains("circular"));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void rejectsEmployeeAsTheirOwnManager() {
        Employee employee = employee(3L);
        when(employeeRepository.findById(3L)).thenReturn(Optional.of(employee));

        assertThrows(IllegalArgumentException.class, () -> service.assignManager(3L, 3L));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void missingEmployeeProfileReturnsNotFound() {
        when(employeeRepository.findById(90L)).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFoundException.class, () -> service.getEmployeeProfile(90L));
    }

    private static Employee employee(Long id) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setName("Employee " + id);
        employee.setEmploymentStatus(EmploymentStatus.ACTIVE);
        return employee;
    }
}
