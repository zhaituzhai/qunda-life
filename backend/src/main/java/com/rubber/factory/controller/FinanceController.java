package com.rubber.factory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rubber.factory.common.Result;
import com.rubber.factory.dto.ProfitDTO;
import com.rubber.factory.entity.PaymentRecord;
import com.rubber.factory.entity.Partner;
import com.rubber.factory.entity.SaleOrder;
import com.rubber.factory.entity.PurchaseOrder;
import com.rubber.factory.service.FinanceService;
import com.rubber.factory.service.PaymentRecordService;
import com.rubber.factory.service.PartnerService;
import com.rubber.factory.service.SaleOrderService;
import com.rubber.factory.service.PurchaseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Tag(name = "财务管理")
@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService financeService;
    private final SaleOrderService saleOrderService;
    private final PurchaseOrderService purchaseOrderService;
    private final PartnerService partnerService;

    @Operation(summary = "获取利润统计")
    @GetMapping("/profit")
    public Result<ProfitDTO> profit() {
        return Result.ok(financeService.getProfit());
    }

    @Operation(summary = "获取应收账款列表")
    @GetMapping("/receivable")
    public Result<List<Map<String, Object>>> receivable() {
        List<SaleOrder> orders = saleOrderService.list(
                new LambdaQueryWrapper<SaleOrder>()
                        .ne(SaleOrder::getStatus, "PAID")
                        .orderByDesc(SaleOrder::getCreateTime));

        List<Long> partnerIds = orders.stream().map(SaleOrder::getPartnerId).distinct().collect(Collectors.toList());
        Map<Long, Partner> partnerMap = partnerIds.isEmpty() ? Map.of() :
                partnerService.listByIds(partnerIds).stream().collect(Collectors.toMap(Partner::getId, Function.identity()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (SaleOrder order : orders) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", order.getId());
            item.put("orderNo", order.getOrderNo());
            item.put("partnerId", order.getPartnerId());
            Partner p = partnerMap.get(order.getPartnerId());
            item.put("partnerName", p != null ? p.getName() : "");
            item.put("totalAmount", order.getTotalAmount());
            item.put("paidAmount", order.getPaidAmount());
            item.put("unpaidAmount", order.getTotalAmount().subtract(order.getPaidAmount()));
            item.put("status", order.getStatus());
            item.put("createTime", order.getCreateTime());
            result.add(item);
        }
        return Result.ok(result);
    }

    @Operation(summary = "获取应付账款列表")
    @GetMapping("/payable")
    public Result<List<Map<String, Object>>> payable() {
        List<PurchaseOrder> orders = purchaseOrderService.list(
                new LambdaQueryWrapper<PurchaseOrder>()
                        .ne(PurchaseOrder::getStatus, "PAID")
                        .orderByDesc(PurchaseOrder::getCreateTime));

        List<Long> partnerIds = orders.stream().map(PurchaseOrder::getPartnerId).distinct().collect(Collectors.toList());
        Map<Long, Partner> partnerMap = partnerIds.isEmpty() ? Map.of() :
                partnerService.listByIds(partnerIds).stream().collect(Collectors.toMap(Partner::getId, Function.identity()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (PurchaseOrder order : orders) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", order.getId());
            item.put("orderNo", order.getOrderNo());
            item.put("partnerId", order.getPartnerId());
            Partner p = partnerMap.get(order.getPartnerId());
            item.put("partnerName", p != null ? p.getName() : "");
            item.put("totalAmount", order.getTotalAmount());
            item.put("paidAmount", order.getPaidAmount());
            item.put("unpaidAmount", order.getTotalAmount().subtract(order.getPaidAmount()));
            item.put("status", order.getStatus());
            item.put("createTime", order.getCreateTime());
            result.add(item);
        }
        return Result.ok(result);
    }
}
