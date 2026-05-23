package com.Medical.Pharmacy.Model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "purchases")
@Data
public class Purchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link to the user who made the purchase
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private Instant timestamp;

    private double totalPrice;

    // List of items in this purchase
    @OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL)
    private List<PurchaseItem> items;
}
