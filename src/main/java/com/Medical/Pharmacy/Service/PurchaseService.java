package com.Medical.Pharmacy.Service;

import com.Medical.Pharmacy.Dto.PurchaseRequest;
import com.Medical.Pharmacy.Dto.PurchaseResponse;
import com.Medical.Pharmacy.Model.Medicine;
import com.Medical.Pharmacy.Model.Purchase;
import com.Medical.Pharmacy.Model.PurchaseItem;
import com.Medical.Pharmacy.Model.User;
import com.Medical.Pharmacy.Repository.MedicineRepository;
import com.Medical.Pharmacy.Repository.PurchaseItemRepository;
import com.Medical.Pharmacy.Repository.PurchaseRepository;
import com.Medical.Pharmacy.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseService {
    private final MedicineRepository medicineRepo;
    private final PurchaseRepository purchaseRepo;
    private final PurchaseItemRepository itemRepo;
    private final UserRepository userRepo;

    @Transactional
    public PurchaseResponse createPurchase(String username, PurchaseRequest request) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Purchase purchase = new Purchase();
        purchase.setUser(user);
        purchase.setTimestamp(Instant.now());

        List<PurchaseItem> items = request.getItems().stream().map(itemDto -> {
            Medicine med = medicineRepo.findById(itemDto.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found: " + itemDto.getMedicineId()));

            if (itemDto.getQuantity() <= 0 || itemDto.getQuantity() > med.getQuantity()) {
                throw new RuntimeException("Invalid quantity for medicine: " + med.getName());
            }

            // Decrease stock
            med.setQuantity(med.getQuantity() - itemDto.getQuantity());
            medicineRepo.save(med);

            PurchaseItem item = new PurchaseItem();
            item.setPurchase(purchase);
            item.setMedicine(med);
            item.setQuantity(itemDto.getQuantity());
            item.setUnitPrice(med.getSellingPrice());
            item.setSubTotal(med.getSellingPrice() * itemDto.getQuantity());
            return item;
        }).collect(Collectors.toList());

        purchase.setItems(items);
        double totalPrice = items.stream().mapToDouble(PurchaseItem::getSubTotal).sum();
        purchase.setTotalPrice(totalPrice);

        // Save the purchase (with cascade saving of items)
        purchaseRepo.save(purchase);

        List<PurchaseResponse.ItemLine> responseItems = items.stream()
                .map(i -> new PurchaseResponse.ItemLine(
                        i.getMedicine().getName(),
                        i.getQuantity(),
                        i.getUnitPrice(),
                        i.getSubTotal()
                ))
                .collect(Collectors.toList());

        return new PurchaseResponse(
                purchase.getId(),
                user.getUsername(),
                purchase.getTimestamp(),
                purchase.getTotalPrice(),
                responseItems
        );
    }

    public List<PurchaseResponse> getUserPurchases(String username) {
        return purchaseRepo.findByUserUsername(username).stream()
                .map(purchase -> {
                    List<PurchaseResponse.ItemLine> itemLines = purchase.getItems().stream()
                            .map(i -> new PurchaseResponse.ItemLine(
                                    i.getMedicine().getName(),
                                    i.getQuantity(),
                                    i.getUnitPrice(),
                                    i.getSubTotal()
                            ))
                            .collect(Collectors.toList());

                    return new PurchaseResponse(
                            purchase.getId(),
                            username,
                            purchase.getTimestamp(),
                            purchase.getTotalPrice(),
                            itemLines
                    );
                })
                .collect(Collectors.toList());
    }
}
