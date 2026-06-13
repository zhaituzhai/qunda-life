package com.rubber.factory.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PurchaseOrderDTO {

    private Long id;

    private Long partnerId;

    private String remark;

    private List<ItemDTO> items;

    @Data
    public static class ItemDTO {
        private Long productId;
        private BigDecimal quantity;
        private BigDecimal unitPrice;
        private BigDecimal amount;
    }
}
