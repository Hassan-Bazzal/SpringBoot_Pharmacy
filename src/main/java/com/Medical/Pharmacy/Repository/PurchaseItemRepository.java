package com.Medical.Pharmacy.Repository;

import com.Medical.Pharmacy.Model.PurchaseItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
public interface PurchaseItemRepository extends JpaRepository<PurchaseItem, Long> {

}
