package com.hms.pharmacy.service;

import com.hms.pharmacy.dto.MedicineDTO;
import com.hms.pharmacy.entity.Medicine;
import com.hms.pharmacy.exception.HMSUException;
import com.hms.pharmacy.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MedicineServiceImpl implements  MedicineService
{
     private final MedicineRepository medicineRepository;

    @Override
    public Long addMedicine(MedicineDTO medicineDTO) throws HMSUException {

        Optional<Medicine> optional =
                medicineRepository.findByNameIgnoreCaseAndDosageIgnoreCase(
                        medicineDTO.getName(),
                        medicineDTO.getDosage());

        if (optional.isPresent()) {
            throw new HMSUException("MEDICINE_ALREADY_EXISTS");
        }
        medicineDTO.setStock(0);

        medicineDTO.setCreatedAt(LocalDateTime.now());

        return medicineRepository.save(medicineDTO.toEntity()).getId();
      }

    @Override
    public MedicineDTO getMedicineById(Long id) throws HMSUException {

        return medicineRepository.findById(id)
                .orElseThrow(() -> new HMSUException("MEDICINE_NOT_FOUND"))
                .toDTO();
    }

    //changed

//    @Override
//    public void updateMedicine(MedicineDTO medicineDTO) throws HMSUException {
//
//        Medicine existingMedicine = medicineRepository
//                .findById(medicineDTO.getId())
//                .orElseThrow(() ->
//                        new HMSUException("MEDICINE_NOT_FOUND"));
//
//        if (!(medicineDTO.getName().equalsIgnoreCase(existingMedicine.getName())
//                && medicineDTO.getDosage().equalsIgnoreCase(existingMedicine.getDosage()))) {
//            Optional<Medicine> optional = medicineRepository
//                    .findByNameIgnoreCaseAndDosageIgnoreCase(
//                            medicineDTO.getName(),
//                            medicineDTO.getDosage());
//
//            if (optional.isPresent()) {
//                throw new HMSUException("MEDICINE_ALREADY_EXISTS");
//            }
//        }
//
//        existingMedicine.setName(medicineDTO.getName());
//        existingMedicine.setDosage(medicineDTO.getDosage());
//        existingMedicine.setCategory(medicineDTO.getCategory());
//        existingMedicine.setType(medicineDTO.getType());
//        existingMedicine.setManufacturer(medicineDTO.getManufacturer());
//        existingMedicine.setUnitPrice(medicineDTO.getUnitPrice());
//
//        medicineRepository.save(existingMedicine);
//    }

    @Override
    public void updateMedicine(MedicineDTO medicineDTO) throws HMSUException {

        Medicine existingMedicine = medicineRepository
                .findById(medicineDTO.getId())
                .orElseThrow(() ->
                        new HMSUException("MEDICINE_NOT_FOUND"));

        if (!(medicineDTO.getName().equalsIgnoreCase(existingMedicine.getName())
                && medicineDTO.getDosage().equalsIgnoreCase(existingMedicine.getDosage()))) {
            Optional<Medicine> optional = medicineRepository
                    .findByNameIgnoreCaseAndDosageIgnoreCase(
                            medicineDTO.getName(),
                            medicineDTO.getDosage());

            if (optional.isPresent()) {
                throw new HMSUException("MEDICINE_ALREADY_EXISTS");
            }
        }

        existingMedicine.setName(medicineDTO.getName());
        existingMedicine.setDosage(medicineDTO.getDosage());
        existingMedicine.setCategory(medicineDTO.getCategory());
        existingMedicine.setType(medicineDTO.getType());
        existingMedicine.setManufacturer(medicineDTO.getManufacturer());
        existingMedicine.setUnitPrice(medicineDTO.getUnitPrice());
        existingMedicine.setStock(medicineDTO.getStock());

        medicineRepository.save(existingMedicine);
    }

    @Override
    public List<MedicineDTO> getAllMedicines() throws HMSUException {
        return medicineRepository.findAll()
                .stream()
                .map(Medicine::toDTO)
                .toList();
    }

    @Override
    public Integer getStockById(Long id) throws HMSUException {

        return medicineRepository.findStockById(id)
                .orElseThrow(() ->
                        new HMSUException("MEDICINE_NOT_FOUND"));
    }

    @Override
    public Integer addStock(Long id, Integer quantity)
            throws HMSUException {

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() ->
                        new HMSUException("MEDICINE_NOT_FOUND"));

        medicine.setStock(
                medicine.getStock() != null
                        ? medicine.getStock() + quantity
                        : quantity
        );

        medicineRepository.save(medicine);

        return medicine.getStock();
    }

    @Override
    public Integer removeStock(Long id, Integer quantity)
            throws HMSUException {

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() ->
                        new HMSUException("MEDICINE_NOT_FOUND"));

        medicine.setStock(
                medicine.getStock() != null
                        ? medicine.getStock() - quantity
                        : 0
        );

        medicineRepository.save(medicine);

        return medicine.getStock();
    }

}
