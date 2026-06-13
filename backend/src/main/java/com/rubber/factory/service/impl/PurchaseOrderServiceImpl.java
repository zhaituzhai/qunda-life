package com.rubber.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rubber.factory.dto.PurchaseOrderDTO;
import com.rubber.factory.entity.Partner;
import com.rubber.factory.entity.Product;
import com.rubber.factory.entity.PurchaseOrder;
import com.rubber.factory.entity.PurchaseOrderItem;
import com.rubber.factory.mapper.PurchaseOrderMapper;
import com.rubber.factory.service.InventoryService;
import com.rubber.factory.service.PartnerService;
import com.rubber.factory.service.ProductService;
import com.rubber.factory.service.PurchaseOrderItemService;
import com.rubber.factory.service.PurchaseOrderService;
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
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder> implements PurchaseOrderService {

    private final PurchaseOrderItemService purchaseOrderItemService;
    private final PartnerService partnerService;
    private final ProductService productService;
    private final InventoryService inventoryService;

    @Override
    @Transactional
    public void saveOrder(PurchaseOrderDTO dto) {
        PurchaseOrder order = new PurchaseOrder();
        if (dto.getId() != null) {
            order.setId(dto.getId());
        }
        order.setOrderNo(generateOrderNo());
        order.setPartnerId(dto.getPartnerId());
        order.setRemark(dto.getRemark());
        order.setStatus("UNPAID");
        order.setPaidAmount(BigDecimal.ZERO);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<PurchaseOrderItem> items = new ArrayList<>();
        for (PurchaseOrderDTO.ItemDTO itemDTO : dto.getItems()) {
            PurchaseOrderItem item = new PurchaseOrderItem();
            item.setProductId(itemDTO.getProductId());
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(itemDTO.getUnitPrice());
            item.setAmount(itemDTO.getQuantity().multiply(itemDTO.getUnitPrice()));
            totalAmount = totalAmount.add(item.getAmount());
            items.add(item);
        }
        order.setTotalAmount(totalAmount);

        this.save(order);

        for (PurchaseOrderItem item : items) {
            item.setOrderId(order.getId());
            purchaseOrderItemService.save(item);
            inventoryService.addStock(item.getProductId(), item.getQuantity());
        }
    }

    @Override
    public List<PurchaseOrder> listWithDetail() {
        List<PurchaseOrder> orders = this.list(new LambdaQueryWrapper<PurchaseOrder>().orderByDesc(PurchaseOrder::getCreateTime));
        if (orders.isEmpty()) {
            return orders;
        }

        List<Long> partnerIds = orders.stream().map(PurchaseOrder::getPartnerId).distinct().collect(Collectors.toList());
        Map<Long, Partner> partnerMap = partnerService.listByIds(partnerIds)
                .stream().collect(Collectors.toMap(Partner::getId, Function.identity()));

        List<Long> orderIds = orders.stream().map(PurchaseOrder::getId).collect(Collectors.toList());
        List<PurchaseOrderItem> allItems = purchaseOrderItemService.list(
                new LambdaQueryWrapper<PurchaseOrderItem>().in(PurchaseOrderItem::getOrderId, orderIds));

        List<Long> productIds = allItems.stream().map(PurchaseOrderItem::getProductId).distinct().collect(Collectors.toList());
        Map<Long, Product> productMap = productIds.isEmpty() ? Map.of() :
                productService.listByIds(productIds).stream().collect(Collectors.toMap(Product::getId, Function.identity()));

        Map<Long, List<PurchaseOrderItem>> itemMap = allItems.stream().collect(Collectors.groupingBy(PurchaseOrderItem::getOrderId));

        for (PurchaseOrder order : orders) {
            Partner partner = partnerMap.get(order.getPartnerId());
            if (partner != null) {
                order.setPartnerName(partner.getName());
            }
            List<PurchaseOrderItem> orderItems = itemMap.getOrDefault(order.getId(), new ArrayList<>());
            for (PurchaseOrderItem item : orderItems) {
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
        return "CG" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", (int) (Math.random() * 1000));
    }
}
