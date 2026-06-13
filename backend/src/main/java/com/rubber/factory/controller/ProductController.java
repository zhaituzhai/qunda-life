package com.rubber.factory.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rubber.factory.common.Result;
import com.rubber.factory.entity.Product;
import com.rubber.factory.service.ProductService;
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

@Tag(name = "产品管理")
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "获取产品列表")
    @GetMapping("/list")
    public Result<List<Product>> list(@Parameter(description = "产品类型") @RequestParam(required = false) String type) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Product::getType, type);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        return Result.ok(productService.list(wrapper));
    }

    @Operation(summary = "分页查询产品")
    @GetMapping("/page")
    public Result<Page<Product>> page(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "产品类型") @RequestParam(required = false) String type) {
        Page<Product> page = new Page<>(current, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Product::getType, type);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        return Result.ok(productService.page(page, wrapper));
    }

    @Operation(summary = "保存产品信息")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody Product product) {
        productService.saveOrUpdate(product);
        return Result.ok();
    }

    @Operation(summary = "删除产品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "产品ID") @PathVariable Long id) {
        productService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "导出产品列表")
    @GetMapping("/export")
    public void export(HttpServletResponse response, @Parameter(description = "产品类型") @RequestParam(required = false) String type) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" +
                URLEncoder.encode("产品列表.xlsx", StandardCharsets.UTF_8));
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Product::getType, type);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        List<Product> list = productService.list(wrapper);
        EasyExcel.write(response.getOutputStream(), Product.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("产品列表")
                .doWrite(list);
    }
}
