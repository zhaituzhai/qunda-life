package com.rubber.factory.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.rubber.factory.common.Result;
import com.rubber.factory.entity.Inventory;
import com.rubber.factory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Tag(name = "库存管理")
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @Operation(summary = "获取库存列表")
    @GetMapping("/list")
    public Result<List<Inventory>> list() {
        return Result.ok(inventoryService.listWithProduct());
    }

    @Operation(summary = "导出库存盘点")
    @GetMapping("/export")
    public void export(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" +
                URLEncoder.encode("库存盘点.xlsx", StandardCharsets.UTF_8));
        List<Inventory> list = inventoryService.listWithProduct();
        EasyExcel.write(response.getOutputStream(), Inventory.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("库存盘点")
                .doWrite(list);
    }
}
