package com.hms.pharmacy.service;


import com.hms.pharmacy.dto.MedicineInventoryDTO;
import com.hms.pharmacy.dto.StockStatus;
import com.hms.pharmacy.entity.MedicineInventory;
import com.hms.pharmacy.exception.HMSUException;
import com.hms.pharmacy.repository.MedicineInventoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class MedicineInventoryServiceImpl implements MedicineInventoryService {
    private final MedicineInventoryRepository medicineInventoryRepository;

    private final MedicineService medicineService;

    @Override
    public List<MedicineInventoryDTO> getAllMedicines() throws HMSUException {

        List<MedicineInventory> inventories =
                (List<MedicineInventory>) medicineInventoryRepository.findAll();

        return inventories.stream()
                .map(MedicineInventory::toDTO)
                .toList();
    }

    @Override
    public MedicineInventoryDTO getMedicineById(Long id) throws HMSUException {

        return medicineInventoryRepository.findById(id)
                .orElseThrow(() ->
                        new HMSUException("INVENTORY_NOT_FOUND"))
                .toDTO();
    }

    private void markExpired(List<MedicineInventory> inventories)
            throws HMSUException {

        for (MedicineInventory inventory : inventories) {
            inventory.setStatus(StockStatus.EXPIRED);
        }

        medicineInventoryRepository.saveAll(inventories);
    }

    @Override
    public MedicineInventoryDTO addMedicine(
            MedicineInventoryDTO medicine)
            throws HMSUException {

        medicine.setAddedDate(LocalDate.now());

        medicineService.addStock(
                medicine.getMedicineId(),
                medicine.getQuantity());

        medicine.setInitialQuantity(medicine.getQuantity());
        medicine.setStatus(StockStatus.ACTIVE);

        return medicineInventoryRepository
                .save(medicine.toEntity())
                .toDTO();
    }


    @Override
    public MedicineInventoryDTO updateMedicine(MedicineInventoryDTO medicine)
            throws HMSUException {

        MedicineInventory existingInventory =
                medicineInventoryRepository.findById(medicine.getId())
                        .orElseThrow(() ->
                                new HMSUException("INVENTORY_NOT_FOUND"));

        existingInventory.setBatchNo(medicine.getBatchNo());

        if (existingInventory.getInitialQuantity() < medicine.getQuantity()) {

            medicineService.addStock(
                    medicine.getMedicineId(),
                    medicine.getQuantity() - existingInventory.getInitialQuantity()
            );

        } else if (existingInventory.getInitialQuantity() > medicine.getQuantity()) {

            medicineService.removeStock(
                    medicine.getMedicineId(),
                    existingInventory.getInitialQuantity() - medicine.getQuantity()
            );
        }

        existingInventory.setQuantity(medicine.getQuantity());
        existingInventory.setInitialQuantity(medicine.getQuantity());
        existingInventory.setExpiryDate(medicine.getExpiryDate());

        return medicineInventoryRepository
                .save(existingInventory)
                .toDTO();
    }


//  logic changed accroding
//    @Override
//    public MedicineInventoryDTO updateMedicine(
//            MedicineInventoryDTO medicine)
//            throws HMSUException {
//
//        MedicineInventory existingInventory =
//                medicineInventoryRepository.findById(medicine.getId())
//                        .orElseThrow(() ->
//                                new HMSUException("INVENTORY_NOT_FOUND"));
//
//        existingInventory.setBatchNo(medicine.getBatchNo());
//
//        // Add new quantity to existing quantity
//        existingInventory.setQuantity(
//                existingInventory.getQuantity() + medicine.getQuantity()
//        );
//
//        // Increase medicine stock by the same amount
//        medicineService.addStock(
//                medicine.getMedicineId(),
//                medicine.getQuantity()
//        );
//
//        existingInventory.setExpiryDate(medicine.getExpiryDate());
//
//        return medicineInventoryRepository
//                .save(existingInventory)
//                .toDTO();
//    }


    @Override
    public void deleteMedicine(Long id) throws HMSUException {

        medicineInventoryRepository.deleteById(id);
    }

    @Override
    @Scheduled(cron = "0 31 14 * * ?")
    public void deleteExpiredMedicines() throws HMSUException {

        System.out.println("Deleting expired Medicine");

        List<MedicineInventory> expiredMedicines =
                medicineInventoryRepository.findByExpiryDateBefore(LocalDate.now());

        for (MedicineInventory medicine : expiredMedicines) {

            medicineService.removeStock(
                    medicine.getMedicine().getId(),
                    medicine.getQuantity()
            );
        }
        this.markExpired(expiredMedicines);
    }


    @Scheduled(cron = "0 28 14 * * ?")
    public void print() {
        System.out.println("Scheduled task running...");
    }

    //check method in case you faced any error

    @Override
    @Transactional
    public String sellStocks(Long medicineId, Integer quantity) throws HMSUException {

        List<MedicineInventory> inventories =
                medicineInventoryRepository
                        .findByMedicineIdAndExpiryDateAfterAndQuantityGreaterThanAndStatusOrderByExpiryDateAsc(
                                medicineId,
                                LocalDate.now(),
                                0,
                                StockStatus.ACTIVE
                        );

        if (inventories.isEmpty()) {
            throw new HMSUException("OUT_OF_STOCK");
        }

        int totalAvailable = inventories.stream()
                .mapToInt(MedicineInventory::getQuantity)
                .sum();

        if (quantity > totalAvailable) {
            throw new HMSUException("INSUFFICIENT_STOCK");
        }

        StringBuilder batchDetails = new StringBuilder();
        int remainingQuantity = quantity;

        for (MedicineInventory inventory : inventories) {

            if (remainingQuantity <= 0) {
                break;
            }

            int availableQuantity = inventory.getQuantity();

            if (availableQuantity <= remainingQuantity) {

                batchDetails.append(
                        String.format(
                                "Batch %s : %d units%n",
                                inventory.getBatchNo(),
                                availableQuantity
                        )
                );

                remainingQuantity -= availableQuantity;

                inventory.setQuantity(0);

                // Optional: Use SOLD_OUT if available
                // inventory.setStatus(StockStatus.SOLD_OUT);

            } else {

                batchDetails.append(
                        String.format(
                                "Batch %s : %d units%n",
                                inventory.getBatchNo(),
                                remainingQuantity
                        )
                );

                inventory.setQuantity(availableQuantity - remainingQuantity);

                remainingQuantity = 0;
            }
        }

        medicineInventoryRepository.saveAll(inventories);

        // Update medicine master stock once
        medicineService.removeStock(medicineId, quantity);

        return batchDetails.toString();
    }
}






