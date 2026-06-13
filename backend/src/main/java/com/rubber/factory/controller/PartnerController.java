package com.rubber.factory.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rubber.factory.common.Result;
import com.rubber.factory.entity.Partner;
import com.rubber.factory.service.PartnerService;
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

@Tag(name = "客商管理")
@RestController
@RequestMapping("/api/partner")
@RequiredArgsConstructor
public class PartnerController {

    private final PartnerService partnerService;

    @Operation(summary = "获取客商列表")
    @GetMapping("/list")
    public Result<List<Partner>> list(@Parameter(description = "客商类型") @RequestParam(required = false) String type) {
        LambdaQueryWrapper<Partner> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Partner::getType, type);
        }
        wrapper.orderByDesc(Partner::getCreateTime);
        return Result.ok(partnerService.list(wrapper));
    }

    @Operation(summary = "分页查询客商")
    @GetMapping("/page")
    public Result<Page<Partner>> page(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "客商类型") @RequestParam(required = false) String type) {
        Page<Partner> page = new Page<>(current, size);
        LambdaQueryWrapper<Partner> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Partner::getType, type);
        }
        wrapper.orderByDesc(Partner::getCreateTime);
        return Result.ok(partnerService.page(page, wrapper));
    }

    @Operation(summary = "保存客商信息")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody Partner partner) {
        partnerService.saveOrUpdate(partner);
        return Result.ok();
    }

    @Operation(summary = "删除客商")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "客商ID") @PathVariable Long id) {
        partnerService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "导出客商列表")
    @GetMapping("/export")
    public void export(HttpServletResponse response, @Parameter(description = "客商类型") @RequestParam(required = false) String type) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" +
                URLEncoder.encode("客商列表.xlsx", StandardCharsets.UTF_8));
        LambdaQueryWrapper<Partner> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Partner::getType, type);
        }
        wrapper.orderByDesc(Partner::getCreateTime);
        List<Partner> list = partnerService.list(wrapper);
        EasyExcel.write(response.getOutputStream(), Partner.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("客商列表")
                .doWrite(list);
    }
}
