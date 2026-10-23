package com.smartstock.service;

import com.smartstock.dto.response.ChartDataDto;
import com.smartstock.dto.response.DashboardSummaryDto;

public interface DashboardService {
    DashboardSummaryDto getDashboardSummary();
    ChartDataDto getChartData();
}
