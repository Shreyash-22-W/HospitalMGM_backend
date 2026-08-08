package com.hms.pharmacy.service;

import com.hms.pharmacy.dto.SaleDTO;
import com.hms.pharmacy.dto.SaleRequest;
import com.hms.pharmacy.exception.HMSUException;

import java.util.List;

public interface SaleService
{

        Long createSale(SaleRequest dto)
                throws HMSUException;

        void updateSale(SaleDTO dto)
                throws HMSUException;

        SaleDTO getSale(Long id)
                throws HMSUException;

        SaleDTO getSaleByPrescriptionId(Long prescriptionId)
                throws HMSUException;


        List<SaleDTO>getAllSales() throws HMSUException;
    }

