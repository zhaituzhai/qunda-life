package com.rubber.factory.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rubber.factory.common.Result;
import com.rubber.factory.entity.DailyExpense;
import com.rubber.factory.service.DailyExpenseService;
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

@Tag(name = "日常支出管理")
@RestController
@RequestMapping("/api/daily-expense")
@RequiredArgsConstructor
public class DailyExpenseController {

    private final DailyExpenseService dailyExpenseService;

    @Operation(summary = "获取日常支出列表")
    @GetMapping("/list")
    public Result<List<DailyExpense>> list() {
        LambdaQueryWrapper<DailyExpense> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(DailyExpense::getCreateTime);
        return Result.ok(dailyExpenseService.list(wrapper));
    }

    @Operation(summary = "分页查询日常支出")
    @GetMapping("/page")
    public Result<Page<DailyExpense>> page(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") int size) {
        Page<DailyExpense> page = new Page<>(current, size);
        LambdaQueryWrapper<DailyExpense> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(DailyExpense::getCreateTime);
        return Result.ok(dailyExpenseService.page(page, wrapper));
    }

    @Operation(summary = "保存日常支出")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody DailyExpense expense) {
        dailyExpenseService.saveOrUpdate(expense);
        return Result.ok();
    }

    @Operation(summary = "删除日常支出")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "支出ID") @PathVariable Long id) {
        dailyExpenseService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "导出日常支出")
    @GetMapping("/export")
    public void export(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" +
                URLEncoder.encode("日常支出.xlsx", StandardCharsets.UTF_8));
        List<DailyExpense> list = dailyExpenseService.list(
                new LambdaQueryWrapper<DailyExpense>().orderByDesc(DailyExpense::getCreateTime));
        EasyExcel.write(response.getOutputStream(), DailyExpense.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("日常支出")
                .doWrite(list);
    }
}
