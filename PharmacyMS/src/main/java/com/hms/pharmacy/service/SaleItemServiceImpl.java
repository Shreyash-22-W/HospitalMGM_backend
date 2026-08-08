package com.hms.pharmacy.service;


import com.hms.pharmacy.dto.SaleItemDTO;
import com.hms.pharmacy.entity.SaleItem;
import com.hms.pharmacy.exception.HMSUException;
import com.hms.pharmacy.repository.SaleItemRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SaleItemServiceImpl implements  SaleItemService
{
    private final SaleItemRepository saleItemRepository;

    private final MedicineInventoryService medicineInventoryService;

    @Override
    public Long createSaleItem(SaleItemDTO saleItemDTO)
            throws HMSUException {

        return saleItemRepository.save(saleItemDTO.toEntity()).getId();
    }

    @Override
    public void createMultipleSaleItem(
            Long saleId,
            Long medicineId,
            List<SaleItemDTO> saleItemDTOs)
            throws HMSUException {

        saleItemDTOs.stream()
                .map(x -> {
                    x.setSaleId(saleId);
                    x.setMedicineId(medicineId);
                    return x.toEntity();
                })
                .forEach(saleItemRepository::save);
    }

    @Override
    public void updateSaleItem(SaleItemDTO saleItemDTO)
            throws HMSUException {

        SaleItem existingSaleItem =
                saleItemRepository.findById(saleItemDTO.getId())
                        .orElseThrow(() ->
                                new HMSUException("SALE_ITEM_NOT_FOUND"));

        existingSaleItem.setQuantity(saleItemDTO.getQuantity());
        existingSaleItem.setUnitPrice(saleItemDTO.getUnitPrice());

        saleItemRepository.save(existingSaleItem);
    }

    @Override
    public List<SaleItemDTO> getSaleItemsBySaleId(Long saleId)
            throws HMSUException {

        return saleItemRepository.findBySaleId(saleId).stream()
                .map(SaleItem::toDTO)
                .toList();
    }

    @Override
    public SaleItemDTO getSaleItem(Long id)
            throws HMSUException {

        return saleItemRepository.findById(id)
                .map(SaleItem::toDTO)
                .orElseThrow(() ->
                        new HMSUException("SALE_ITEM_NOT_FOUND"));
    }


    @Override
    @Transactional
    public void createSaleItems(Long saleId, List<SaleItemDTO> saleItemDTOs)
            throws HMSUException {

        List<SaleItem> saleItems = saleItemDTOs.stream()
                .map(dto -> {
                    dto.setSaleId(saleId);
                    return dto.toEntity();
                })
                .toList();

        saleItemRepository.saveAll(saleItems);
    }


}
