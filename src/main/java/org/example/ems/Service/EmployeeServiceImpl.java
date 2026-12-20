package org.example.ems.Service;

import org.example.ems.DTO.EmployeeFilterDTO;
import org.example.ems.DTO.EmployeeHistoryDTO;
import org.example.ems.DTO.EmployeeRequestDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Entity.*;
import org.example.ems.Exception.*;
import org.example.ems.Repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {
    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceImpl.class);
    private static final String SYSTEM_ACTOR = "system (authentication not configured)";

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeHistoryRepository historyRepository;
    private final EmployeeCodeSequenceRepository codeSequenceRepository;
    private final CloudinaryService cloudinaryService;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository,
                               EmployeeHistoryRepository historyRepository,
                               EmployeeCodeSequenceRepository codeSequenceRepository,
                               CloudinaryService cloudinaryService) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.historyRepository = historyRepository;
        this.codeSequenceRepository = codeSequenceRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @Override
    @Transactional
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO dto) {
        validateDates(dto, null);
        if (employeeRepository.findByEmailIgnoreCase(dto.getEmail()).isPresent())
            throw new DuplicateEmailException("Employee email already exists: " + dto.getEmail());
        if (dto.getPhone() != null && !employeeRepository.findByPhone(dto.getPhone()).isEmpty())
            throw new DuplicatePhoneException("Employee phone already exists: " + dto.getPhone());

        Employee employee = new Employee();
        applyRequest(employee, dto, true);
        employee.setEmployeeCode(generateEmployeeCode());
        employee.setEmploymentStatus(EmploymentStatus.ACTIVE);
        Employee saved = employeeRepository.saveAndFlush(employee);
        logger.info("Created employee {} with code {}", saved.getId(), saved.getEmployeeCode());
        return convertToDTO(saved);
    }

    @Override
    @Transactional
    public boolean deleteEmployee(Long id) {
        Employee employee = requireEmployee(id);
        if (!employee.getTeamMembers().isEmpty())
            throw new IllegalStateException("Reassign this employee's direct reports before deleting the record.");
        if (employee.getProfilePhotoPublicId() != null) cloudinaryService.delete(employee.getProfilePhotoPublicId());
        employeeRepository.delete(employee);
        logger.info("Deleted employee {}", id);
        return true;
    }

    @Override
    public EmployeeResponseDTO getEmployeeId(Long id) { return convertToDTO(requireEmployee(id)); }

    @Override
    public EmployeeResponseDTO getEmployeeProfile(Long id) { return convertToDTO(requireEmployee(id)); }

    @Override
    public List<EmployeeResponseDTO> getAllEmployees() {
        return employeeRepository.findAll().stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO dto) { return updateEmployeeProfile(id, dto); }

    @Override
    @Transactional
    public EmployeeResponseDTO updateEmployeeProfile(Long id, EmployeeRequestDTO dto) {
        Employee employee = requireEmployee(id);
        validateDates(dto, employee);
        employeeRepository.findByEmailIgnoreCase(dto.getEmail()).filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> { throw new DuplicateEmailException("Email already exists: " + dto.getEmail()); });
        boolean duplicatePhone = employeeRepository.findByPhone(dto.getPhone()).stream()
                .anyMatch(existing -> !existing.getId().equals(id));
        if (duplicatePhone) throw new DuplicatePhoneException("Phone already exists: " + dto.getPhone());

        Employee snapshot = copyForAudit(employee);
        applyRequest(employee, dto, false);
        recordChanges(employee, snapshot);
        return convertToDTO(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeResponseDTO updateEmploymentStatus(Long id, EmploymentStatus status) {
        return updateEmploymentStatus(id, status, null);
    }

    @Override
    @Transactional
    public EmployeeResponseDTO updateEmploymentStatus(Long id, EmploymentStatus status, LocalDate requestedExitDate) {
        if (status == null) throw new IllegalArgumentException("Employment status is required.");
        Employee employee = requireEmployee(id);
        EmploymentStatus oldStatus = employee.getEmploymentStatus() == null ? EmploymentStatus.ACTIVE : employee.getEmploymentStatus();
        if (oldStatus == status) return convertToDTO(employee);
        if (oldStatus == EmploymentStatus.RESIGNED || oldStatus == EmploymentStatus.TERMINATED)
            throw new IllegalStateException("A departed employee cannot be reactivated or moved to another status.");

        LocalDate newExitDate = requestedExitDate;
        if (status == EmploymentStatus.RESIGNED || status == EmploymentStatus.TERMINATED) {
            if (newExitDate == null) newExitDate = LocalDate.now();
            if (employee.getJoiningDate() != null && newExitDate.isBefore(employee.getJoiningDate()))
                throw new IllegalArgumentException("Exit date cannot be before joining date.");
        } else {
            if (requestedExitDate != null) throw new IllegalArgumentException("Active and on-leave employees cannot have an exit date.");
            newExitDate = null;
        }
        audit(employee, "employmentStatus", oldStatus.name(), status.name());
        if (!Objects.equals(employee.getExitDate(), newExitDate))
            audit(employee, "exitDate", value(employee.getExitDate()), value(newExitDate));
        employee.setEmploymentStatus(status);
        employee.setExitDate(newExitDate);
        return convertToDTO(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeResponseDTO assignManager(Long employeeId, Long managerId) {
        if (managerId == null) return removeManager(employeeId);
        Employee employee = requireEmployee(employeeId);
        Employee manager = requireEmployee(managerId);
        if (employeeId.equals(managerId)) throw new IllegalArgumentException("An employee cannot report to themselves.");
        if (manager.getEmploymentStatus() != EmploymentStatus.ACTIVE)
            throw new IllegalArgumentException("Only active employees can be assigned as reporting managers.");
        Employee cursor = manager;
        Set<Long> visited = new HashSet<>();
        while (cursor != null && visited.add(cursor.getId())) {
            if (cursor.getId().equals(employeeId)) throw new IllegalArgumentException("This assignment would create a circular reporting relationship.");
            cursor = cursor.getManager();
        }
        Long oldId = employee.getManager() == null ? null : employee.getManager().getId();
        if (Objects.equals(oldId, managerId)) return convertToDTO(employee);
        audit(employee, "reportingManager", managerLabel(employee.getManager()), managerLabel(manager));
        employee.setManager(manager);
        return convertToDTO(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeResponseDTO removeManager(Long employeeId) {
        Employee employee = requireEmployee(employeeId);
        if (employee.getManager() != null) {
            audit(employee, "reportingManager", managerLabel(employee.getManager()), null);
            employee.setManager(null);
            employeeRepository.save(employee);
        }
        return convertToDTO(employee);
    }

    @Override
    public List<EmployeeResponseDTO> getTeamMembers(Long managerId) {
        requireEmployee(managerId);
        return employeeRepository.findByManager_Id(managerId).stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public String uploadProfilePhoto(Long employeeId, MultipartFile file) {
        Employee employee = requireEmployee(employeeId);
        CloudinaryService.UploadedImage uploaded = cloudinaryService.upload(employeeId, file);
        String oldUrl = employee.getProfilePhotoUrl();
        String oldPublicId = employee.getProfilePhotoPublicId();
        try {
            employee.setProfilePhotoUrl(uploaded.url());
            employee.setProfilePhotoPublicId(uploaded.publicId());
            audit(employee, "profilePhotoUrl", oldUrl, uploaded.url());
            employeeRepository.save(employee);
            if (oldPublicId != null) {
                try { cloudinaryService.delete(oldPublicId); }
                catch (RuntimeException cleanup) { logger.warn("Could not clean up replaced profile photo for employee {}", employeeId, cleanup); }
            }
            return uploaded.url();
        } catch (RuntimeException ex) {
            try { cloudinaryService.delete(uploaded.publicId()); } catch (RuntimeException cleanup) { ex.addSuppressed(cleanup); }
            throw ex;
        }
    }

    @Override
    @Transactional
    public void removeProfilePhoto(Long employeeId) {
        Employee employee = requireEmployee(employeeId);
        if (employee.getProfilePhotoPublicId() == null && employee.getProfilePhotoUrl() == null) return;
        String oldUrl = employee.getProfilePhotoUrl();
        String oldId = employee.getProfilePhotoPublicId();
        employee.setProfilePhotoUrl(null);
        employee.setProfilePhotoPublicId(null);
        audit(employee, "profilePhotoUrl", oldUrl, null);
        employeeRepository.save(employee);
        if (oldId != null) {
            try { cloudinaryService.delete(oldId); }
            catch (RuntimeException cleanup) { logger.warn("Could not clean up removed profile photo for employee {}", employeeId, cleanup); }
        }
    }

    @Override
    public Page<EmployeeResponseDTO> filterEmployees(EmployeeFilterDTO filter, Pageable pageable) {
        if (filter.getJoiningDateFrom() != null && filter.getJoiningDateTo() != null && filter.getJoiningDateFrom().isAfter(filter.getJoiningDateTo()))
            throw new IllegalArgumentException("Joining date start must be on or before the end date.");
        Set<String> sortable = Set.of("id", "name", "employeeCode", "email", "phone", "salary", "age", "designation", "employmentStatus", "employmentType", "joiningDate", "probationEndDate", "exitDate");
        pageable.getSort().forEach(order -> {
            if (!sortable.contains(order.getProperty())) throw new IllegalArgumentException("Unsupported employee sort field: " + order.getProperty());
        });
        if (pageable.isPaged() && pageable.getPageSize() > 100)
            pageable = PageRequest.of(pageable.getPageNumber(), 100, pageable.getSort());
        return employeeRepository.findAll(EmployeeSpecifications.matching(filter), pageable).map(this::convertToDTO);
    }

    @Override
    public List<EmployeeHistoryDTO> getEmployeeHistory(Long employeeId) {
        requireEmployee(employeeId);
        return historyRepository.findByEmployee_IdOrderByChangedAtDescIdDesc(employeeId).stream().map(history -> {
            EmployeeHistoryDTO dto = new EmployeeHistoryDTO();
            dto.setId(history.getId()); dto.setFieldName(history.getFieldName()); dto.setOldValue(history.getOldValue());
            dto.setNewValue(history.getNewValue()); dto.setChangedBy(history.getChangedBy()); dto.setChangedAt(history.getChangedAt());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public String generateEmployeeCode() {
        EmployeeCodeSequence sequence = codeSequenceRepository.findBySequenceName("employee")
                .orElseThrow(() -> new IllegalStateException("Employee code sequence has not been initialized. Apply the database migration first."));
        long number = sequence.getNextValue();
        sequence.setNextValue(number + 1);
        codeSequenceRepository.save(sequence);
        return String.format(Locale.ROOT, "EMP-%04d", number);
    }

    @Override public List<EmployeeResponseDTO> getEmployeeDepartment(String department) {
        return employeeRepository.findByDepartment_NameIgnoreCase(department).stream().map(this::convertToDTO).toList();
    }
    @Override public List<EmployeeResponseDTO> getEmployeeByName(String name) {
        return employeeRepository.findByNameContainingIgnoreCase(name).stream().map(this::convertToDTO).toList();
    }
    @Override public EmployeeResponseDTO getEmployeeByEmail(String email) {
        return convertToDTO(employeeRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new EmployeeNotFoundException("Employee not found with email: " + email)));
    }
    @Override public List<EmployeeResponseDTO> GetEmployeeByPhone(String phone) {
        return employeeRepository.findByPhone(phone).stream().map(this::convertToDTO).toList();
    }
    @Override public List<EmployeeResponseDTO> GetEmployeeBySalary(Double salary) {
        return employeeRepository.findBySalary(BigDecimal.valueOf(salary)).stream().map(this::convertToDTO).toList();
    }
    @Override public List<EmployeeResponseDTO> GetEmployeeByAge(int age) {
        return employeeRepository.findByAge(age).stream().map(this::convertToDTO).toList();
    }
    @Override public List<EmployeeResponseDTO> findEmployeeByDesignation(String designation) {
        return employeeRepository.findByDesignationIgnoreCase(designation).stream().map(this::convertToDTO).toList();
    }
    @Override public List<EmployeeResponseDTO> findEmployeeByGender(String gender) {
        return employeeRepository.findByGenderIgnoreCase(gender).stream().map(this::convertToDTO).toList();
    }
    @Override public List<EmployeeResponseDTO> getEmployeesByDepartmentId(Long id) {
        if (!departmentRepository.existsById(id)) throw new DepartmentNotFoundException("Department not found with ID: " + id);
        return employeeRepository.findByDepartment_Id(id).stream().map(this::convertToDTO).toList();
    }

    private Employee requireEmployee(Long id) {
        return employeeRepository.findById(id).orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));
    }

    private void applyRequest(Employee employee, EmployeeRequestDTO dto, boolean creating) {
        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found with ID: " + dto.getDepartmentId()));
        employee.setName(dto.getName().trim()); employee.setDepartment(department); employee.setEmail(dto.getEmail().trim());
        employee.setPhone(dto.getPhone().trim()); employee.setSalary(dto.getSalary()); employee.setAge(dto.getAge());
        employee.setDesignation(dto.getDesignation()); employee.setGender(dto.getGender());
        if (creating || dto.getDateOfBirth() != null) employee.setDateOfBirth(dto.getDateOfBirth());
        employee.setAddress(dto.getAddress()); employee.setEmergencyContact(dto.getEmergencyContact());
        employee.setJoiningDate(dto.getJoiningDate() == null ? (creating ? LocalDate.now() : employee.getJoiningDate()) : dto.getJoiningDate());
        employee.setProbationEndDate(dto.getProbationEndDate() == null ? (creating && employee.getJoiningDate() != null ? employee.getJoiningDate().plusMonths(3) : employee.getProbationEndDate()) : dto.getProbationEndDate());
        if (dto.getEmploymentType() != null) employee.setEmploymentType(dto.getEmploymentType());
        else if (creating) employee.setEmploymentType(EmploymentType.FULL_TIME);
        if (creating) employee.setEmploymentStatus(EmploymentStatus.ACTIVE);
        if (dto.getManagerId() != null) {
            Employee manager = requireEmployee(dto.getManagerId());
            validateManagerChain(employee.getId(), manager);
            employee.setManager(manager);
        } else if (creating) employee.setManager(null);
        if (employee.getEmploymentStatus() == EmploymentStatus.ACTIVE || employee.getEmploymentStatus() == EmploymentStatus.ON_LEAVE) employee.setExitDate(null);
    }

    private void validateDates(EmployeeRequestDTO dto, Employee existing) {
        LocalDate joining = dto.getJoiningDate() != null ? dto.getJoiningDate() : existing == null ? LocalDate.now() : existing.getJoiningDate();
        LocalDate probation = dto.getProbationEndDate() != null ? dto.getProbationEndDate() : existing == null ? joining.plusMonths(3) : existing.getProbationEndDate();
        if (joining != null && probation != null && probation.isBefore(joining)) throw new IllegalArgumentException("Probation end date cannot be before joining date.");
        if (dto.getDateOfBirth() != null) {
            int calculatedAge = java.time.Period.between(dto.getDateOfBirth(), LocalDate.now()).getYears();
            if (dto.getAge() != null && calculatedAge != dto.getAge()) throw new IllegalArgumentException("Age does not match the date of birth.");
        }
        if (existing != null && existing.getExitDate() != null && joining != null && existing.getExitDate().isBefore(joining))
            throw new IllegalArgumentException("Exit date cannot be before joining date.");
    }

    private void validateManagerChain(Long employeeId, Employee manager) {
        if (employeeId != null && employeeId.equals(manager.getId())) throw new IllegalArgumentException("An employee cannot report to themselves.");
        if (manager.getEmploymentStatus() != EmploymentStatus.ACTIVE) throw new IllegalArgumentException("Only active employees can be assigned as reporting managers.");
        Set<Long> visited = new HashSet<>();
        Employee current = manager;
        while (current != null && visited.add(current.getId())) {
            if (employeeId != null && employeeId.equals(current.getId())) throw new IllegalArgumentException("This assignment would create a circular reporting relationship.");
            current = current.getManager();
        }
    }

    private EmployeeResponseDTO convertToDTO(Employee employee) {
        EmployeeResponseDTO dto = new EmployeeResponseDTO();
        dto.setId(employee.getId()); dto.setName(employee.getName()); dto.setEmail(employee.getEmail()); dto.setPhone(employee.getPhone());
        dto.setSalary(employee.getSalary()); dto.setAge(employee.getAge()); dto.setDesignation(employee.getDesignation()); dto.setGender(employee.getGender());
        dto.setEmployeeCode(employee.getEmployeeCode()); dto.setDateOfBirth(employee.getDateOfBirth()); dto.setJoiningDate(employee.getJoiningDate());
        dto.setProbationEndDate(employee.getProbationEndDate()); dto.setExitDate(employee.getExitDate()); dto.setEmploymentType(employee.getEmploymentType());
        dto.setEmploymentStatus(employee.getEmploymentStatus()); dto.setProfilePhotoUrl(employee.getProfilePhotoUrl()); dto.setAddress(employee.getAddress()); dto.setEmergencyContact(employee.getEmergencyContact());
        if (employee.getDepartment() != null) { dto.setDepartment(employee.getDepartment().getName()); dto.setDepartmentId(employee.getDepartment().getId()); dto.setDepartmentName(employee.getDepartment().getName()); }
        if (employee.getManager() != null) { dto.setManagerId(employee.getManager().getId()); dto.setManagerName(employee.getManager().getName()); }
        return dto;
    }

    private Employee copyForAudit(Employee employee) {
        Employee copy = new Employee();
        copy.setName(employee.getName()); copy.setEmail(employee.getEmail()); copy.setPhone(employee.getPhone()); copy.setSalary(employee.getSalary());
        copy.setDepartment(employee.getDepartment()); copy.setDesignation(employee.getDesignation()); copy.setEmploymentType(employee.getEmploymentType());
        copy.setDateOfBirth(employee.getDateOfBirth()); copy.setJoiningDate(employee.getJoiningDate()); copy.setProbationEndDate(employee.getProbationEndDate());
        copy.setExitDate(employee.getExitDate()); copy.setAddress(employee.getAddress()); copy.setEmergencyContact(employee.getEmergencyContact());
        copy.setManager(employee.getManager()); copy.setProfilePhotoUrl(employee.getProfilePhotoUrl());
        return copy;
    }

    private void recordChanges(Employee current, Employee old) {
        auditIfChanged(current, "name", old.getName(), current.getName()); auditIfChanged(current, "email", old.getEmail(), current.getEmail());
        auditIfChanged(current, "phone", old.getPhone(), current.getPhone()); auditIfChanged(current, "department", old.getDepartment() == null ? null : old.getDepartment().getName(), current.getDepartment() == null ? null : current.getDepartment().getName());
        auditIfChanged(current, "designation", old.getDesignation(), current.getDesignation()); auditIfChanged(current, "salary", value(old.getSalary()), value(current.getSalary()));
        auditIfChanged(current, "joiningDate", value(old.getJoiningDate()), value(current.getJoiningDate())); auditIfChanged(current, "probationEndDate", value(old.getProbationEndDate()), value(current.getProbationEndDate()));
        auditIfChanged(current, "dateOfBirth", value(old.getDateOfBirth()), value(current.getDateOfBirth())); auditIfChanged(current, "address", old.getAddress(), current.getAddress());
        auditIfChanged(current, "emergencyContact", old.getEmergencyContact(), current.getEmergencyContact());
        auditIfChanged(current, "employmentType", value(old.getEmploymentType()), value(current.getEmploymentType()));
        auditIfChanged(current, "reportingManager", managerLabel(old.getManager()), managerLabel(current.getManager()));
    }

    private void auditIfChanged(Employee employee, String field, String oldValue, String newValue) { if (!Objects.equals(oldValue, newValue)) audit(employee, field, oldValue, newValue); }
    private void audit(Employee employee, String field, String oldValue, String newValue) {
        EmployeeHistory item = new EmployeeHistory(); item.setEmployee(employee); item.setFieldName(field); item.setOldValue(oldValue); item.setNewValue(newValue); item.setChangedBy(SYSTEM_ACTOR);
        historyRepository.save(item);
    }
    private static String value(Object value) { return value == null ? null : value.toString(); }
    private static String managerLabel(Employee manager) { return manager == null ? null : manager.getEmployeeCode() + " · " + manager.getName(); }
}
