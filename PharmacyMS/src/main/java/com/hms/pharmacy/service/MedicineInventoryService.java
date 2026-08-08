package com.hms.pharmacy.service;

import com.hms.pharmacy.dto.MedicineInventoryDTO;
import com.hms.pharmacy.exception.HMSUException;

import java.util.List;

public interface MedicineInventoryService
{
    List<MedicineInventoryDTO> getAllMedicines() throws HMSUException;

    MedicineInventoryDTO getMedicineById(Long id) throws HMSUException;

    MedicineInventoryDTO addMedicine(MedicineInventoryDTO medicine) throws HMSUException;

    MedicineInventoryDTO updateMedicine(MedicineInventoryDTO medicine) throws HMSUException;

    String sellStocks(Long medicineId, Integer quantity) throws HMSUException;


    void deleteMedicine(Long id) throws HMSUException;

    public  void deleteExpiredMedicines() throws HMSUException;
}
