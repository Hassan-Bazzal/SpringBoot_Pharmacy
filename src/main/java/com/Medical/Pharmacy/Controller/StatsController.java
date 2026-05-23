package com.Medical.Pharmacy.Controller;

import com.Medical.Pharmacy.Dto.MonthlyCountDto;
import com.Medical.Pharmacy.Dto.MonthlyProfitDto;
import com.Medical.Pharmacy.Dto.PurchaseResponse;
import com.Medical.Pharmacy.Service.PurchaseService;
import com.Medical.Pharmacy.Service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {
    private final StatsService statsService;
    private final PurchaseService purchaseService;


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/purchases/monthly")
    public ResponseEntity<List<MonthlyCountDto>> monthlyPurchases() {
        return ResponseEntity.ok(statsService.getMonthlyPurchaseCounts());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/purchases/user/{username}")
    public ResponseEntity<List<PurchaseResponse>> userPurchases(@PathVariable String username) {
        return ResponseEntity.ok(purchaseService.getUserPurchases(username));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/profits/monthly")
    public ResponseEntity<List<MonthlyProfitDto>> monthlyProfits() {
        return ResponseEntity.ok(statsService.getMonthlyProfits());
    }
}
