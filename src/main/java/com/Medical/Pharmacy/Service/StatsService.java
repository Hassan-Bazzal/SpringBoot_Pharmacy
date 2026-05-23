package com.Medical.Pharmacy.Service;


import com.Medical.Pharmacy.Dto.MonthlyCountDto;
import com.Medical.Pharmacy.Dto.MonthlyProfitDto;
import com.Medical.Pharmacy.Model.Purchase;
import com.Medical.Pharmacy.Model.PurchaseItem;
import com.Medical.Pharmacy.Repository.PurchaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;
import java.util.stream.*;

@Service
@RequiredArgsConstructor
public class StatsService {
    private final PurchaseRepository purchaseRepo;

    public List<MonthlyCountDto> getMonthlyPurchaseCounts() {
        // Group by YearMonth and count
        Map<YearMonth, Long> counts = purchaseRepo.findAll().stream()
                .collect(Collectors.groupingBy(
                        p -> YearMonth.from(p.getTimestamp().atZone(ZoneId.systemDefault())),
                        Collectors.counting()
                ));

        return counts.entrySet().stream()
                .map(e -> new MonthlyCountDto(
                        e.getKey().getYear(),
                        e.getKey().getMonthValue(),
                        e.getValue()
                ))
                .sorted(Comparator.comparing((MonthlyCountDto d) -> YearMonth.of(d.getYear(), d.getMonth())))
                .collect(Collectors.toList());
    }

    public List<MonthlyProfitDto> getMonthlyProfits() {
        // Accumulate profit = sum(item.subTotal - item.quantity*medicine.costPrice)
        Map<YearMonth, Double> profits = new HashMap<>();

        purchaseRepo.findAll().forEach(purchase -> {
            YearMonth ym = YearMonth.from(purchase.getTimestamp().atZone(ZoneId.systemDefault()));
            double monthProfit = purchase.getItems().stream()
                    .mapToDouble(item ->
                            item.getSubTotal()
                                    - item.getQuantity() * item.getMedicine().getCostPrice()
                    )
                    .sum();
            profits.merge(ym, monthProfit, Double::sum);
        });

        return profits.entrySet().stream()
                .map(e -> new MonthlyProfitDto(
                        e.getKey().getYear(),
                        e.getKey().getMonthValue(),
                        e.getValue()
                ))
                .sorted(Comparator.comparing((MonthlyProfitDto d) -> YearMonth.of(d.getYear(), d.getMonth())))
                .collect(Collectors.toList());
    }
}
