package com.hms.pharmacy.service;


import com.hms.pharmacy.dto.SaleItemDTO;
import com.hms.pharmacy.exception.HMSUException;

import java.util.List;

public interface SaleItemService {

    Long createSaleItem(SaleItemDTO saleItemDTO)
            throws HMSUException;

    void createSaleItems(Long saleId, List<SaleItemDTO> saleItemDTOS) throws HMSUException;

    void createMultipleSaleItem(
            Long saleId,
            Long medicineId,
            List<SaleItemDTO> saleItemDTOs)
            throws HMSUException;

    void updateSaleItem(SaleItemDTO saleItemDTO)
            throws HMSUException;

    List<SaleItemDTO> getSaleItemsBySaleId(Long saleId)
            throws HMSUException;

    SaleItemDTO getSaleItem(Long id)
            throws HMSUException;
}
