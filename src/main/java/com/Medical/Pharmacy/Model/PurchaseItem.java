package com.Medical.Pharmacy.Model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "purchase_items")
@Data
public class PurchaseItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link to the purchase this item belongs to
    @ManyToOne
    @JoinColumn(name = "purchase_id")
    private Purchase purchase;

    // Link to the medicine bought
    @ManyToOne
    @JoinColumn(name = "medicine_id")
    private Medicine medicine;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private double unitPrice;  // Selling price at time of purchase

    @Column(nullable = false)
    private double subTotal;
}
