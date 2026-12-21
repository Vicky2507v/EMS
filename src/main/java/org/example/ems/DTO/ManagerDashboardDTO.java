package org.example.ems.DTO;
public record ManagerDashboardDTO(String managerName, String departmentName, long directReports, long activeReports, long onLeaveReports) {}
