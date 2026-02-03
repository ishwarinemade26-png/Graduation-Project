package com.hms.pharmacy.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.hms.pharmacy.dto.MedicineInventoryDTO;
import com.hms.pharmacy.dto.StockStatus;
import com.hms.pharmacy.entity.Medicine;
import com.hms.pharmacy.entity.MedicineInventory;
import com.hms.pharmacy.exception.HmsException;
import com.hms.pharmacy.repository.MedicineInventoryRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class MedicineInventoryServiceImpl implements MedicineInventoryService{

    private final MedicineInventoryRepository medicineInventoryRepository;
    private final MedicineService medicineService;

    @Override
    public List<MedicineInventoryDTO> getAllMedicines() throws HmsException {
       List<MedicineInventory> inventories = (List<MedicineInventory>)medicineInventoryRepository.findAll();
       return inventories.stream().map(MedicineInventory::toDTO).toList();
    }

    @Override
    public MedicineInventoryDTO getMedicineById(Long id) throws HmsException {
        return medicineInventoryRepository.findById(id).orElseThrow(() -> new HmsException("INVENTORY_NOT_FOUND")).toDTO();
    }

    @Override
    public MedicineInventoryDTO addMedicine(MedicineInventoryDTO medicine) throws HmsException {
        var existingInventoryOpt = medicineInventoryRepository
                .findByMedicineIdAndBatchNoAndExpiryDate(medicine.getMedicineId(),
                                                        medicine.getBatchNo(),
                                                        medicine.getExpiryDate());
        if (existingInventoryOpt.isPresent()) {
            throw new HmsException("Record already exists for this medicine, batch, and expiry date");
        }
        MedicineInventory inventory = medicine.toEntity();
        inventory.setAddedDate(LocalDate.now());
        inventory.setInitialQuantity(medicine.getQuantity());
        inventory.setStatus(StockStatus.ACTIVE);
        medicineService.addStock(medicine.getMedicineId(), medicine.getQuantity());
        return medicineInventoryRepository.save(inventory).toDTO();
    }

@Override
public MedicineInventoryDTO updateMedicine(Long id, MedicineInventoryDTO medicine) throws HmsException {
    MedicineInventory existingInventory = medicineInventoryRepository.findById(id).orElseThrow(() -> new HmsException("INVENTORY_NOT_FOUND"));

    existingInventory.setBatchNo(medicine.getBatchNo());

    if(existingInventory.getInitialQuantity() < medicine.getQuantity()){
        medicineService.addStock(medicine.getMedicineId(), medicine.getQuantity() - existingInventory.getInitialQuantity());
    }else if (existingInventory.getInitialQuantity() > medicine.getQuantity()){
        medicineService.removeStock(medicine.getMedicineId(), existingInventory.getInitialQuantity() - medicine.getQuantity());
    }

    existingInventory.setQuantity(medicine.getQuantity());
    existingInventory.setInitialQuantity(medicine.getQuantity());
    existingInventory.setExpiryDate(medicine.getExpiryDate());

    return medicineInventoryRepository.save(existingInventory).toDTO();
}

    @Override
    public void deleteMedicine(Long id) throws HmsException {
        medicineInventoryRepository.deleteById(id);
    }

    private void markExpired(List<MedicineInventory> inventories) throws HmsException{
        for(MedicineInventory inventory : inventories){
            inventory.setStatus(StockStatus.EXPIRED);
        }
        medicineInventoryRepository.saveAll(inventories);
    }

    @Override
    @Scheduled(cron = "0 17 22 * * ?")
    public void deleteExpiredMedicines() throws HmsException {
        System.out.println("Deleting expired Medicines...");
        List<MedicineInventory>expiredMedicines = medicineInventoryRepository.findByExpiryDateBefore(LocalDate.now());
        for(MedicineInventory medicine : expiredMedicines){
            medicineService.removeStock(medicine.getMedicine().getId(), medicine.getQuantity());
        }
        this.markExpired(expiredMedicines);
    } 

    // @Scheduled(cron = "0 24 0 * * ?")
    // public void print() {
    //     System.out.println("Scheduled task running...");
    // }

@Override
@Transactional
public void deleteStock(Long stockId) throws HmsException {
    // Fetch inventory record
    MedicineInventory inventory = medicineInventoryRepository.findById(stockId)
        .orElseThrow(() -> new HmsException("STOCK_NOT_FOUND"));

    Long medicineId = inventory.getMedicine().getId();

    // Reduce medicine stock by inventory quantity using MedicineService
    medicineService.removeStock(medicineId, inventory.getQuantity());

    // Delete the inventory record
    medicineInventoryRepository.delete(inventory);
}

// @Override
// @Transactional
// public String sellStock(Long medicineId, Integer quantity) throws HmsException {
//     List<MedicineInventory> inventories = medicineInventoryRepository
//         .findByMedicineIdAndExpiryDateAfterAndQuantityGreaterThanAndStatusOrderByExpiryDateAsc(
//             medicineId, LocalDate.now(), 0, StockStatus.ACTIVE);

//     if (inventories.isEmpty()) {
//         throw new HmsException("OUT_OF_STOCK");
//     }

//     StringBuilder batchDetails = new StringBuilder();
//     int remainingQuantity = quantity;

//     for (MedicineInventory inventory : inventories) {
//         if (remainingQuantity <= 0) break;

//         int availableQuantity = inventory.getQuantity();

//         if (availableQuantity <= remainingQuantity) {
//             batchDetails.append(String.format("Batch %s: %d units\n", inventory.getBatchNo(), availableQuantity));
//             remainingQuantity -= availableQuantity;
//             inventory.setQuantity(0);
//             inventory.setStatus(StockStatus.EXPIRED);
//         } else {
//             batchDetails.append(String.format("Batch %s: %d units\n", inventory.getBatchNo(), remainingQuantity));
//             inventory.setQuantity(availableQuantity - remainingQuantity);
//             remainingQuantity = 0;
//         }
//     }

//     if (remainingQuantity > 0) {
//         throw new HmsException("INSUFFICIENT_STOCK");
//     }

//     medicineService.removeStock(medicineId, quantity);
//     medicineInventoryRepository.saveAll(inventories);

//     return batchDetails.toString();
// }

@Override
@Transactional
public String sellStock(Long medicineId, Integer quantity) throws HmsException {
    List<MedicineInventory> inventories = medicineInventoryRepository
        .findByMedicineIdAndExpiryDateAfterAndQuantityGreaterThanAndStatusOrderByExpiryDateAsc(
            medicineId, LocalDate.now(), 0, StockStatus.ACTIVE);

    if (inventories.isEmpty()) {
        throw new HmsException("OUT_OF_STOCK");
    }

    int remainingQuantity = quantity;
    String usedBatchNo = null; // store which batch was used

    for (MedicineInventory inventory : inventories) {
        if (remainingQuantity <= 0) break;

        int availableQuantity = inventory.getQuantity();

        if (availableQuantity <= remainingQuantity) {
            remainingQuantity -= availableQuantity;
            inventory.setQuantity(0);
            inventory.setStatus(StockStatus.EXPIRED);
            usedBatchNo = inventory.getBatchNo(); // last used batch
        } else {
            inventory.setQuantity(availableQuantity - remainingQuantity);
            usedBatchNo = inventory.getBatchNo();
            remainingQuantity = 0;
        }
    }

    if (remainingQuantity > 0) {
        throw new HmsException("INSUFFICIENT_STOCK");
    }

    medicineService.removeStock(medicineId, quantity);
    medicineInventoryRepository.saveAll(inventories);

    return usedBatchNo; // ✅ return a single batch number
}


}
