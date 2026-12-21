package org.example.ems;

import org.example.ems.Controller.EmployeeController;
import org.example.ems.DTO.EmployeeRequestDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Entity.Employee;
import org.example.ems.Exception.DuplicateEmailException;
import org.example.ems.Exception.DuplicatePhoneException;
import org.example.ems.Exception.EmployeeNotFoundException;
import org.example.ems.Exception.GlobalExceptionHandler;
import org.example.ems.Repository.EmployeeRepository;
import org.example.ems.Service.EmployeeService;
import org.example.ems.Service.EmployeeExportService;
import org.example.ems.Service.UserAccountManagementService;
import org.example.ems.Service.EmployeeStatsService;
import org.example.ems.Security.JwtAuthenticationFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @MockitoBean
    private EmployeeExportService employeeExportService;

    @MockitoBean
    private UserAccountManagementService accountManagement;

    @MockitoBean
    private EmployeeStatsService statsService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private EmployeeRepository employeeRepository;

    @Test
    void shouldReturnNotFoundWhenEmployeeIdDoesNotExist() throws Exception {

        when(employeeService.getEmployeeId(99L))
                .thenThrow(new EmployeeNotFoundException(
                        "Employee not found with id: 99"
                ));

        mockMvc.perform(get("/api/displayById/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Employee not found with id: 99"));
    }

    @Test
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {
        when(employeeService.createEmployee(
                any(EmployeeRequestDTO.class)))
                .thenThrow(new DuplicateEmailException(
                        "Employee with email 'alice@example.com' already exists"));

        String validBody = """
                {
                  "name": "Alice",
                  "departmentId": 1,
                  "email": "alice@example.com",
                  "phone": "1234567890",
                  "salary": 75000.0,
                  "age": 28,
                  "designation": "Developer",
                  "gender": "Female"
                }
                """;

        mockMvc.perform(post("/api/addEmployee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Employee with email 'alice@example.com' already exists"))
                .andExpect(jsonPath("$.path").value("/api/addEmployee"));
    }

    @Test
    void shouldReturnConflictWhenPhoneAlreadyExists() throws Exception {
        when(employeeService.createEmployee(
                any(EmployeeRequestDTO.class)))
                .thenThrow(new DuplicatePhoneException(
                        "Employee with phone '1234567890' already exists"));

        String validBody = """
                {
                  "name": "Alice",
                  "departmentId": 1,
                  "email": "alice@example.com",
                  "phone": "1234567890",
                  "salary": 75000.0,
                  "age": 28,
                  "designation": "Developer",
                  "gender": "Female"
                }
                """;

        mockMvc.perform(post("/api/addEmployee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Employee with phone '1234567890' already exists"));
    }

    @Test
    void shouldReturnBadRequestWithFieldErrorsWhenValidationFails() throws Exception {
        String invalidBody = """
                {
                  "name": "",
                  "department": "",
                  "email": "not-an-email",
                  "phone": "",
                  "salary": 75000.0,
                  "age": 28,
                  "designation": "",
                  "gender": ""
                }
                """;

        mockMvc.perform(post("/api/addEmployee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void shouldReturnBadRequestWhenPathVariableTypeMismatches() throws Exception {
        mockMvc.perform(get("/api/displayById/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid value 'abc' for parameter 'id'"));
    }

    @Test
    void shouldReturnBadRequestWhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post("/api/addEmployee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed JSON request body"));
    }

    @Test
    void shouldReturnInternalServerErrorForUnhandledException() throws Exception {

        when(employeeService.getAllEmployees())
                .thenThrow(new RuntimeException("Something went wrong"));

        mockMvc.perform(get("/api/findAll"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message")
                        .value("An unexpected internal error occurred"));
    }

    @Test
    void shouldReturnNotFoundForMissingEmployeeAttributeQueries() throws Exception {
        when(employeeService.getEmployeeByName("Unknown")).thenReturn(Collections.emptyList());
        when(employeeService.getEmployeeByEmail("missing@example.com")).thenThrow(new EmployeeNotFoundException("Employee not found with email: missing@example.com"));
        when(employeeService.GetEmployeeByPhone("0000000000")).thenReturn(Collections.emptyList());
        when(employeeService.GetEmployeeBySalary(999999.0)).thenReturn(Collections.emptyList());
        when(employeeService.GetEmployeeByAge(99)).thenReturn(Collections.emptyList());
        when(employeeService.findEmployeeByDesignation("Astronaut")).thenReturn(Collections.emptyList());
        when(employeeService.findEmployeeByGender("Other")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/employee/name/Unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No employees found with name: Unknown"));

        mockMvc.perform(get("/api/employee/email/missing@example.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with email: missing@example.com"));

        mockMvc.perform(get("/api/employee/phone/0000000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No employees found with phone: 0000000000"));

        mockMvc.perform(get("/api/employee/salary/999999.0"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No employees found with salary: 999999.0"));

        mockMvc.perform(get("/api/employee/age/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No employees found with age: 99"));

        mockMvc.perform(get("/api/employee/designation/Astronaut"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No employees found with designation: Astronaut"));

        mockMvc.perform(get("/api/employee/gender/Other"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No employees found with gender: Other"));
    }
}
