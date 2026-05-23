package com.Medical.Pharmacy.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseResponse {
    private Long purchaseId;        // The generated ID of the purchase
    private String username;        // Who made the purchase
    private Instant timestamp;      // When it happened
    private double totalPrice;      // Sum of all line subtotals
    private List<ItemLine> lines;   // Details of each item

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemLine {
        private String medicineName;  // Name of the medicine
        private int quantity;         // How many units were bought
        private double unitPrice;     // Price per unit at time of purchase
        private double subTotal;      // unitPrice * quantity
    }
}
