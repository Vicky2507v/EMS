package org.example.ems;

import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.example.ems.DTO.EmployeeFilterDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.Service.EmployeeExportService;
import org.example.ems.Service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeExportServiceTest {
    @Mock EmployeeService employeeService;

    @Test
    void createsExcelWithEmployeeHeadingsAndTypedSalaryAndDates() throws Exception {
        EmployeeResponseDTO person = new EmployeeResponseDTO();
        person.setEmployeeCode("EMP-0011"); person.setName("Riya Das"); person.setSalary(new BigDecimal("65000.25"));
        person.setJoiningDate(LocalDate.of(2024, 2, 3)); person.setEmploymentStatus(org.example.ems.Entity.EmploymentStatus.ACTIVE);
        when(employeeService.filterEmployees(any(EmployeeFilterDTO.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(person)));

        byte[] bytes = new EmployeeExportService(employeeService).export(new EmployeeFilterDTO());
        try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(bytes))) {
            var sheet = workbook.getSheet("Employees");
            assertEquals("Employee Code", sheet.getRow(0).getCell(0).getStringCellValue());
            assertEquals("EMP-0011", sheet.getRow(1).getCell(0).getStringCellValue());
            assertEquals(65000.25, sheet.getRow(1).getCell(6).getNumericCellValue(), 0.001);
            assertTrue(org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(sheet.getRow(1).getCell(9)));
        }
    }
}
