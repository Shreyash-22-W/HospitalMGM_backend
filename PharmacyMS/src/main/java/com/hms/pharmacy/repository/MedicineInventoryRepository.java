package com.hms.pharmacy.repository;

import com.hms.pharmacy.dto.StockStatus;
import com.hms.pharmacy.entity.MedicineInventory;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;

public interface MedicineInventoryRepository extends CrudRepository <MedicineInventory,Long>
{

    List<MedicineInventory> findByExpiryDateBefore(LocalDate date);

    List<MedicineInventory> findByMedicineIdAndExpiryDateAfterAndQuantityGreaterThanAndStatusOrderByExpiryDateAsc(
            Long medicineId,
            LocalDate date,
            Integer quantity,
            StockStatus status);
}
