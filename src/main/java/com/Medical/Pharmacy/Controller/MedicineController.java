package com.Medical.Pharmacy.Controller;

import com.Medical.Pharmacy.Model.Medicine;
import com.Medical.Pharmacy.Repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.Medical.Pharmacy.Dto.MedicineUpdateDto;
import org.springframework.web.bind.annotation.PatchMapping;
import java.util.Optional;
import org.springframework.web.bind.annotation.DeleteMapping;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.List;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineRepository medicineRepository;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<Medicine> addMedicine(@RequestBody Medicine medicine) {
        Medicine saved = medicineRepository.save(medicine);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // GET: View all medicines
    @GetMapping
    public ResponseEntity<List<Medicine>> getAllMedicines() {
        List<Medicine> all = medicineRepository.findAll();
        return ResponseEntity.ok(all);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMedicine(@PathVariable Long id) {
        // Check if the medicine exists
        if (!medicineRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Medicine not found");
        }

        // Delete the medicine
        medicineRepository.deleteById(id);

        // Return success message with HTTP status 200
        return ResponseEntity.ok("Medicine deleted successfully");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    public ResponseEntity<Medicine> patchMedicine(
            @PathVariable Long id,
            @RequestBody MedicineUpdateDto dto) {

        Optional<Medicine> opt = medicineRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Medicine med = opt.get();
        // Update only the fields provided
        if (dto.getCostPrice() != null) {
            med.setCostPrice(dto.getCostPrice());
        }
        if (dto.getSellingPrice() != null) {
            med.setSellingPrice(dto.getSellingPrice());
        }
        if (dto.getQuantity() != null) {
            med.setQuantity(dto.getQuantity());
        }
        Medicine updated = medicineRepository.save(med);
        return ResponseEntity.ok(updated);
}
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/notifications")
    public ResponseEntity<Map<String, List<Medicine>>> getNotifications() {
        int LOW_STOCK_THRESHOLD = 5;
        List<Medicine> all = medicineRepository.findAll();

        List<Medicine> outOfStock = all.stream()
                .filter(m -> m.getQuantity() == 0)
                .collect(Collectors.toList());
        List<Medicine> lowStock = all.stream()
                .filter(m -> m.getQuantity() > 0 && m.getQuantity() <= LOW_STOCK_THRESHOLD)
                .collect(Collectors.toList());

        Map<String, List<Medicine>> result = Map.of(
                "outOfStock", outOfStock,
                "lowStock", lowStock
        );
        return ResponseEntity.ok(result);
    }

    // PATCH /{id}, DELETE /{id}, etc.
}

