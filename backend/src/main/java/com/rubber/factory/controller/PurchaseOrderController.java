package com.rubber.factory.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.rubber.factory.common.Result;
import com.rubber.factory.dto.PurchaseOrderDTO;
import com.rubber.factory.entity.PurchaseOrder;
import com.rubber.factory.service.PurchaseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Tag(name = "采购单管理")
@RestController
@RequestMapping("/api/purchase-order")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @Operation(summary = "获取采购单列表")
    @GetMapping("/list")
    public Result<List<PurchaseOrder>> list() {
        return Result.ok(purchaseOrderService.listWithDetail());
    }

    @Operation(summary = "保存采购单")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody PurchaseOrderDTO dto) {
        purchaseOrderService.saveOrder(dto);
        return Result.ok();
    }

    @Operation(summary = "删除采购单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "采购单ID") @PathVariable Long id) {
        purchaseOrderService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "导出采购单列表")
    @GetMapping("/export")
    public void export(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" +
                URLEncoder.encode("采购单列表.xlsx", StandardCharsets.UTF_8));
        List<PurchaseOrder> list = purchaseOrderService.listWithDetail();
        EasyExcel.write(response.getOutputStream(), PurchaseOrder.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("采购单列表")
                .doWrite(list);
    }
}
