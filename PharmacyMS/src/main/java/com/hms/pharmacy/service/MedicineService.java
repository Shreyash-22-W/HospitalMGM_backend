package com.hms.pharmacy.service;

import com.hms.pharmacy.dto.MedicineDTO;
import com.hms.pharmacy.exception.HMSUException;

import java.util.List;

public interface MedicineService
{
    public Long addMedicine(MedicineDTO medicineDTO) throws HMSUException;

    public MedicineDTO getMedicineById(Long id) throws HMSUException;

    public void updateMedicine( MedicineDTO medicineDTO) throws HMSUException;

    public List<MedicineDTO> getAllMedicines() throws HMSUException;

    public Integer getStockById(Long id) throws HMSUException;

    public Integer addStock(Long id, Integer quantity)
            throws HMSUException;

    public Integer removeStock(Long id, Integer quantity)
            throws HMSUException;



}
