package com.smartstock.service;

import com.smartstock.dto.response.ProductDto;
import com.smartstock.dto.response.ReorderSuggestionDto;

import java.util.List;

public interface AlertService {
    List<ProductDto> getLowStockAlerts();
    List<ProductDto> getOutOfStockAlerts();
    List<ReorderSuggestionDto> getReorderSuggestions();
}
