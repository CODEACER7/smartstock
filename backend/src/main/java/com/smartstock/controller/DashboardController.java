package com.smartstock.controller;

import com.smartstock.dto.response.ApiResponse;
import com.smartstock.dto.response.ChartDataDto;
import com.smartstock.dto.response.DashboardSummaryDto;
import com.smartstock.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryDto>> getDashboardSummary() {
        DashboardSummaryDto summary = dashboardService.getDashboardSummary();
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @GetMapping("/charts")
    public ResponseEntity<ApiResponse<ChartDataDto>> getChartData() {
        ChartDataDto chartData = dashboardService.getChartData();
        return ResponseEntity.ok(ApiResponse.success(chartData));
    }
}
