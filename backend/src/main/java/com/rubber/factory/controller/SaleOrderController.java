package com.rubber.factory.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.rubber.factory.common.Result;
import com.rubber.factory.dto.SaleOrderDTO;
import com.rubber.factory.entity.SaleOrder;
import com.rubber.factory.service.SaleOrderService;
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

@Tag(name = "销售单管理")
@RestController
@RequestMapping("/api/sale-order")
@RequiredArgsConstructor
public class SaleOrderController {

    private final SaleOrderService saleOrderService;

    @Operation(summary = "获取销售单列表")
    @GetMapping("/list")
    public Result<List<SaleOrder>> list() {
        return Result.ok(saleOrderService.listWithDetail());
    }

    @Operation(summary = "保存销售单")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody SaleOrderDTO dto) {
        saleOrderService.saveOrder(dto);
        return Result.ok();
    }

    @Operation(summary = "删除销售单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "销售单ID") @PathVariable Long id) {
        saleOrderService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "导出销售单列表")
    @GetMapping("/export")
    public void export(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" +
                URLEncoder.encode("销售单列表.xlsx", StandardCharsets.UTF_8));
        List<SaleOrder> list = saleOrderService.listWithDetail();
        EasyExcel.write(response.getOutputStream(), SaleOrder.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("销售单列表")
                .doWrite(list);
    }
}
