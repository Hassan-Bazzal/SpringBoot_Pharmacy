package com.Medical.Pharmacy.Controller;


import com.Medical.Pharmacy.Dto.PurchaseRequest;
import com.Medical.Pharmacy.Dto.PurchaseResponse;
import com.Medical.Pharmacy.Service.PurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    // 1. Create a new purchase
    @PostMapping
    public ResponseEntity<PurchaseResponse> createPurchase(
            Authentication authentication,
            @RequestBody PurchaseRequest request) {
        // Get logged-in username from authentication object
        String username = authentication.getName();
        PurchaseResponse response = purchaseService.createPurchase(username, request);
        return ResponseEntity.ok(response);  // Return purchase details
    }

    // 2. Get all purchases for the logged-in user
    @GetMapping
    public ResponseEntity<List<PurchaseResponse>> getMyPurchases(Authentication authentication) {
        String username = authentication.getName();
        List<PurchaseResponse> purchases = purchaseService.getUserPurchases(username);
        return ResponseEntity.ok(purchases);  // Return all purchases for the user
    }
}
