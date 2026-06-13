package com.rubber.factory.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProfitDTO {

    private BigDecimal totalSale;

    private BigDecimal totalPurchase;

    private BigDecimal totalExpense;

    private BigDecimal profit;
}
