package com.rubber.factory.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rubber.factory.common.Result;
import com.rubber.factory.entity.PaymentRecord;
import com.rubber.factory.entity.Partner;
import com.rubber.factory.entity.SaleOrder;
import com.rubber.factory.entity.PurchaseOrder;
import com.rubber.factory.service.PaymentRecordService;
import com.rubber.factory.service.PartnerService;
import com.rubber.factory.service.SaleOrderService;
import com.rubber.factory.service.PurchaseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Tag(name = "收付款记录管理")
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentRecordController {

    private final PaymentRecordService paymentRecordService;
    private final PartnerService partnerService;
    private final SaleOrderService saleOrderService;
    private final PurchaseOrderService purchaseOrderService;

    @Operation(summary = "获取收付款记录列表")
    @GetMapping("/list")
    public Result<List<PaymentRecord>> list(@Parameter(description = "记录类型") @RequestParam(required = false) String type) {
        LambdaQueryWrapper<PaymentRecord> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(PaymentRecord::getType, type);
        }
        wrapper.orderByDesc(PaymentRecord::getCreateTime);
        List<PaymentRecord> records = paymentRecordService.list(wrapper);

        List<Long> partnerIds = records.stream().map(PaymentRecord::getPartnerId).distinct().collect(Collectors.toList());
        if (!partnerIds.isEmpty()) {
            Map<Long, Partner> partnerMap = partnerService.listByIds(partnerIds)
                    .stream().collect(Collectors.toMap(Partner::getId, Function.identity()));
            for (PaymentRecord r : records) {
                Partner p = partnerMap.get(r.getPartnerId());
                if (p != null) {
                    r.setPartnerName(p.getName());
                }
            }
        }
        return Result.ok(records);
    }

    @Operation(summary = "保存收付款记录")
    @PostMapping("/save")
    @Transactional
    public Result<Void> save(@RequestBody PaymentRecord record) {
        paymentRecordService.save(record);

        if (record.getOrderId() != null && "RECEIVE".equals(record.getType())) {
            SaleOrder order = saleOrderService.getById(record.getOrderId());
            if (order != null) {
                order.setPaidAmount(order.getPaidAmount().add(record.getAmount()));
                if (order.getPaidAmount().compareTo(order.getTotalAmount()) >= 0) {
                    order.setStatus("PAID");
                } else {
                    order.setStatus("PARTIAL");
                }
                saleOrderService.updateById(order);
            }
        } else if (record.getOrderId() != null && "PAY".equals(record.getType())) {
            PurchaseOrder order = purchaseOrderService.getById(record.getOrderId());
            if (order != null) {
                order.setPaidAmount(order.getPaidAmount().add(record.getAmount()));
                if (order.getPaidAmount().compareTo(order.getTotalAmount()) >= 0) {
                    order.setStatus("PAID");
                } else {
                    order.setStatus("PARTIAL");
                }
                purchaseOrderService.updateById(order);
            }
        }
        return Result.ok();
    }

    @Operation(summary = "删除收付款记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "记录ID") @PathVariable Long id) {
        paymentRecordService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "导出收付款记录")
    @GetMapping("/export")
    public void export(HttpServletResponse response, @Parameter(description = "记录类型") @RequestParam(required = false) String type) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" +
                URLEncoder.encode("收付款记录.xlsx", StandardCharsets.UTF_8));
        LambdaQueryWrapper<PaymentRecord> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(PaymentRecord::getType, type);
        }
        wrapper.orderByDesc(PaymentRecord::getCreateTime);
        List<PaymentRecord> list = paymentRecordService.list(wrapper);
        EasyExcel.write(response.getOutputStream(), PaymentRecord.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("收付款记录")
                .doWrite(list);
    }
}
