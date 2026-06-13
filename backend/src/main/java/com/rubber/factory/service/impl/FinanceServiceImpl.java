package com.rubber.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rubber.factory.dto.ProfitDTO;
import com.rubber.factory.entity.DailyExpense;
import com.rubber.factory.entity.PaymentRecord;
import com.rubber.factory.entity.PurchaseOrder;
import com.rubber.factory.entity.SaleOrder;
import com.rubber.factory.service.DailyExpenseService;
import com.rubber.factory.service.FinanceService;
import com.rubber.factory.service.PaymentRecordService;
import com.rubber.factory.service.PurchaseOrderService;
import com.rubber.factory.service.SaleOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private final SaleOrderService saleOrderService;
    private final PurchaseOrderService purchaseOrderService;
    private final DailyExpenseService dailyExpenseService;

    @Override
    public ProfitDTO getProfit() {
        ProfitDTO dto = new ProfitDTO();

        List<SaleOrder> saleOrders = saleOrderService.list();
        BigDecimal totalSale = saleOrders.stream()
                .map(SaleOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalSale(totalSale);

        List<PurchaseOrder> purchaseOrders = purchaseOrderService.list();
        BigDecimal totalPurchase = purchaseOrders.stream()
                .map(PurchaseOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalPurchase(totalPurchase);

        List<DailyExpense> expenses = dailyExpenseService.list();
        BigDecimal totalExpense = expenses.stream()
                .map(DailyExpense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalExpense(totalExpense);

        dto.setProfit(totalSale.subtract(totalPurchase).subtract(totalExpense));
        return dto;
    }
}
