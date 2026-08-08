package com.hms.pharmacy.service;

import com.hms.pharmacy.dto.SaleDTO;
import com.hms.pharmacy.dto.SaleItemDTO;
import com.hms.pharmacy.dto.SaleRequest;
import com.hms.pharmacy.entity.Sale;
import com.hms.pharmacy.exception.HMSUException;
import com.hms.pharmacy.repository.SaleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SaleServiceImpl implements SaleService
{
   private final SaleRepository saleRepository;

   private  final SaleItemService saleItemService;

   private  final  MedicineInventoryService medicineInventoryService;


    @Override
    @Transactional
    public Long createSale(SaleRequest dto) throws HMSUException {

        if (dto.getPrescriptionId() != null &&
                saleRepository.existsByPrescriptionId(dto.getPrescriptionId())) {

            throw new HMSUException("SALE_ALREADY_EXISTS");
        }

        for (SaleItemDTO saleItem : dto.getSaleItems()) {
            medicineInventoryService.sellStocks(
                    saleItem.getMedicineId(),
                    saleItem.getQuantity()
            );
        }

        Sale sale = new Sale(
                null,
                dto.getPrescriptionId(),
                dto.getBuyerName(),
                dto.getBuyerContact(),
                LocalDateTime.now(),
                dto.getTotalAmount()
        );

        sale = saleRepository.save(sale);

        saleItemService.createSaleItems(
                sale.getId(),
                dto.getSaleItems()
        );

        return sale.getId();
    }

//    @Override
//    @Transactional
//    public Long createSale(SaleRequest dto) throws HMSUException {
//
//        if (saleRepository.existsByPrescriptionId(dto.getPrescriptionId())) {
//            throw new HMSUException("SALE_ALREADY_EXISTS");
//        }
//
//        // Reduce stock only once
//        for (SaleItemDTO saleItem : dto.getSaleItems()) {
//            medicineInventoryService.sellStocks(
//                    saleItem.getMedicineId(),
//                    saleItem.getQuantity()
//            );
//        }
//
//        Sale sale = new Sale(
//                null,
//                dto.getPrescriptionId(),
//                LocalDateTime.now(),
//                dto.getTotalAmount()
//        );
//
//        sale = saleRepository.save(sale);
//
//        saleItemService.createSaleItems(
//                sale.getId(),
//                dto.getSaleItems()
//        );
//
//        return sale.getId();
//    }

    @Override
    public void updateSale(SaleDTO dto) throws HMSUException {

        Sale sale = saleRepository.findById(dto.getId())
                .orElseThrow(() ->
                        new HMSUException("SALE_NOT_FOUND"));

        sale.setSaleDate(dto.getSaleDate());
        sale.setTotalAmount(dto.getTotalAmount());

        saleRepository.save(sale);
    }
    @Override
    public SaleDTO getSale(Long id) throws HMSUException {

        return saleRepository.findById(id)
                .orElseThrow(() ->
                        new HMSUException("SALE_NOT_FOUND"))
                .toDTO();
    }

    @Override
    public SaleDTO getSaleByPrescriptionId(Long prescriptionId)
            throws HMSUException {

        return saleRepository.findByPrescriptionId(prescriptionId)
                .orElseThrow(() ->
                        new HMSUException("SALE_NOT_FOUND"))
                .toDTO();
    }

    @Override
    public List<SaleDTO> getAllSales() throws HMSUException {

        return saleRepository.findAll()
                .stream()
                .map(Sale::toDTO)
                .toList();
    }

}
