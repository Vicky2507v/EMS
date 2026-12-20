
package org.example.ems.Service;

import org.example.ems.DTO.EmployeeFilterDTO;
import org.example.ems.DTO.EmployeeHistoryDTO;
import org.example.ems.DTO.EmployeeRequestDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Entity.EmploymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface EmployeeService {

    EmployeeResponseDTO createEmployee(EmployeeRequestDTO dto);

    boolean deleteEmployee(Long id);

    EmployeeResponseDTO getEmployeeId(Long id);

    List<EmployeeResponseDTO> getAllEmployees();

    EmployeeResponseDTO updateEmployee(
            Long id, EmployeeRequestDTO dto);

    List<EmployeeResponseDTO> getEmployeeDepartment(
            String department);

    List<EmployeeResponseDTO> getEmployeeByName(String name);

    EmployeeResponseDTO getEmployeeByEmail(String email);

    List<EmployeeResponseDTO> GetEmployeeByPhone(String phone);

    List<EmployeeResponseDTO> GetEmployeeBySalary(Double salary);

    List<EmployeeResponseDTO> GetEmployeeByAge(int age);

    List<EmployeeResponseDTO> findEmployeeByDesignation(String designation);

    List<EmployeeResponseDTO> findEmployeeByGender(String gender);

    List<EmployeeResponseDTO> getEmployeesByDepartmentId(Long departmentId);

    String generateEmployeeCode();

    EmployeeResponseDTO getEmployeeProfile(Long id);

    EmployeeResponseDTO updateEmployeeProfile(Long id, EmployeeRequestDTO dto);

    EmployeeResponseDTO updateEmploymentStatus(Long id, EmploymentStatus status);

    EmployeeResponseDTO updateEmploymentStatus(Long id, EmploymentStatus status, java.time.LocalDate exitDate);

    EmployeeResponseDTO assignManager(Long employeeId, Long managerId);

    EmployeeResponseDTO removeManager(Long employeeId);

    List<EmployeeResponseDTO> getTeamMembers(Long managerId);

    String uploadProfilePhoto(Long employeeId, MultipartFile file);

    void removeProfilePhoto(Long employeeId);

    Page<EmployeeResponseDTO> filterEmployees(EmployeeFilterDTO filter, Pageable pageable);

    List<EmployeeHistoryDTO> getEmployeeHistory(Long employeeId);

}
