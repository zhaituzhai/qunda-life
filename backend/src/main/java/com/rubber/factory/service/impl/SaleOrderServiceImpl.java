package com.rubber.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rubber.factory.dto.SaleOrderDTO;
import com.rubber.factory.entity.Partner;
import com.rubber.factory.entity.Product;
import com.rubber.factory.entity.SaleOrder;
import com.rubber.factory.entity.SaleOrderItem;
import com.rubber.factory.mapper.SaleOrderMapper;
import com.rubber.factory.service.InventoryService;
import com.rubber.factory.service.PartnerService;
import com.rubber.factory.service.ProductService;
import com.rubber.factory.service.SaleOrderService;
import com.rubber.factory.service.SaleOrderItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SaleOrderServiceImpl extends ServiceImpl<SaleOrderMapper, SaleOrder> implements SaleOrderService {

    private final SaleOrderItemService saleOrderItemService;
    private final PartnerService partnerService;
    private final ProductService productService;
    private final InventoryService inventoryService;

    @Override
    @Transactional
    public void saveOrder(SaleOrderDTO dto) {
        SaleOrder order = new SaleOrder();
        if (dto.getId() != null) {
            order.setId(dto.getId());
        }
        order.setOrderNo(generateOrderNo());
        order.setPartnerId(dto.getPartnerId());
        order.setRemark(dto.getRemark());
        order.setStatus("UNPAID");
        order.setPaidAmount(BigDecimal.ZERO);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<SaleOrderItem> items = new ArrayList<>();
        for (SaleOrderDTO.ItemDTO itemDTO : dto.getItems()) {
            SaleOrderItem item = new SaleOrderItem();
            item.setProductId(itemDTO.getProductId());
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(itemDTO.getUnitPrice());
            item.setAmount(itemDTO.getQuantity().multiply(itemDTO.getUnitPrice()));
            totalAmount = totalAmount.add(item.getAmount());
            items.add(item);
        }
        order.setTotalAmount(totalAmount);

        this.save(order);

        for (SaleOrderItem item : items) {
            item.setOrderId(order.getId());
            saleOrderItemService.save(item);
            inventoryService.reduceStock(item.getProductId(), item.getQuantity());
        }
    }

    @Override
    public List<SaleOrder> listWithDetail() {
        List<SaleOrder> orders = this.list(new LambdaQueryWrapper<SaleOrder>().orderByDesc(SaleOrder::getCreateTime));
        if (orders.isEmpty()) {
            return orders;
        }

        List<Long> partnerIds = orders.stream().map(SaleOrder::getPartnerId).distinct().collect(Collectors.toList());
        Map<Long, Partner> partnerMap = partnerService.listByIds(partnerIds)
                .stream().collect(Collectors.toMap(Partner::getId, Function.identity()));

        List<Long> orderIds = orders.stream().map(SaleOrder::getId).collect(Collectors.toList());
        List<SaleOrderItem> allItems = saleOrderItemService.list(
                new LambdaQueryWrapper<SaleOrderItem>().in(SaleOrderItem::getOrderId, orderIds));

        List<Long> productIds = allItems.stream().map(SaleOrderItem::getProductId).distinct().collect(Collectors.toList());
        Map<Long, Product> productMap = productIds.isEmpty() ? Map.of() :
                productService.listByIds(productIds).stream().collect(Collectors.toMap(Product::getId, Function.identity()));

        Map<Long, List<SaleOrderItem>> itemMap = allItems.stream().collect(Collectors.groupingBy(SaleOrderItem::getOrderId));

        for (SaleOrder order : orders) {
            Partner partner = partnerMap.get(order.getPartnerId());
            if (partner != null) {
                order.setPartnerName(partner.getName());
            }
            List<SaleOrderItem> orderItems = itemMap.getOrDefault(order.getId(), new ArrayList<>());
            for (SaleOrderItem item : orderItems) {
                Product product = productMap.get(item.getProductId());
                if (product != null) {
                    item.setProductName(product.getName());
                    item.setProductSpec(product.getSpec());
                    item.setProductUnit(product.getUnit());
                }
            }
            order.setItems(orderItems);
        }
        return orders;
    }

    private String generateOrderNo() {
        return "XS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", (int) (Math.random() * 1000));
    }
}
