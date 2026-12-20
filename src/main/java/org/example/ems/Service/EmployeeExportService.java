package org.example.ems.Service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.ems.DTO.EmployeeFilterDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.Date;
import java.util.List;

@Service
public class EmployeeExportService {
    private final EmployeeService employeeService;
    public EmployeeExportService(EmployeeService employeeService) { this.employeeService = employeeService; }

    public byte[] export(EmployeeFilterDTO filter) {
        Page<EmployeeResponseDTO> page = employeeService.filterEmployees(filter, Pageable.unpaged(Sort.by("name").ascending()));
        List<EmployeeResponseDTO> employees = page.getContent();
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Employees");
            String[] headers = {"Employee Code", "Name", "Department", "Email", "Phone", "Designation", "Salary", "Employment Status", "Employment Type", "Joining Date", "Probation End Date", "Exit Date", "Reporting Manager"};
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont(); font.setBold(true); font.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(font); headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex()); headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            CellStyle dateStyle = workbook.createCellStyle(); dateStyle.setDataFormat(workbook.createDataFormat().getFormat("yyyy-mm-dd"));
            CellStyle salaryStyle = workbook.createCellStyle(); salaryStyle.setDataFormat(workbook.createDataFormat().getFormat("₹#,##0.00"));
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) { Cell cell = header.createCell(i); cell.setCellValue(headers[i]); cell.setCellStyle(headerStyle); }
            int rowIndex = 1;
            for (EmployeeResponseDTO employee : employees) {
                Row row = sheet.createRow(rowIndex++);
                put(row, 0, employee.getEmployeeCode()); put(row, 1, employee.getName()); put(row, 2, employee.getDepartmentName());
                put(row, 3, employee.getEmail()); put(row, 4, employee.getPhone()); put(row, 5, employee.getDesignation());
                if (employee.getSalary() != null) { Cell cell = row.createCell(6); cell.setCellValue(employee.getSalary().doubleValue()); cell.setCellStyle(salaryStyle); }
                put(row, 7, employee.getEmploymentStatus() == null ? null : employee.getEmploymentStatus().name());
                put(row, 8, employee.getEmploymentType() == null ? null : employee.getEmploymentType().name());
                date(row, 9, employee.getJoiningDate(), dateStyle);
                date(row, 10, employee.getProbationEndDate(), dateStyle);
                date(row, 11, employee.getExitDate(), dateStyle);
                put(row, 12, employee.getManagerName());
            }
            sheet.createFreezePane(0, 1); sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0, Math.max(0, rowIndex - 1), 0, headers.length - 1));
            int[] widths = {18, 26, 24, 34, 20, 26, 16, 22, 20, 18, 22, 16, 26};
            for (int i = 0; i < widths.length; i++) sheet.setColumnWidth(i, widths[i] * 256);
            workbook.write(output); return output.toByteArray();
        } catch (IOException ex) { throw new IllegalStateException("Could not create employee workbook.", ex); }
    }

    private static void put(Row row, int index, String value) { if (value != null) row.createCell(index).setCellValue(value); }
    private static void date(Row row, int index, java.time.LocalDate value, CellStyle style) {
        if (value != null) { Cell cell = row.createCell(index); cell.setCellValue(Date.valueOf(value)); cell.setCellStyle(style); }
    }
}
