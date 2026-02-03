package com.hms.pharmacy.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.hms.pharmacy.dto.StockStatus;
import com.hms.pharmacy.entity.MedicineInventory;

public interface MedicineInventoryRepository extends CrudRepository<MedicineInventory, Long>{

     Optional<MedicineInventory> findByMedicineIdAndBatchNoAndExpiryDate(Long medicineId, String batchNo, LocalDate expiryDate);

     List<MedicineInventory>findByExpiryDateBefore(LocalDate date);

     List<MedicineInventory> findByMedicineIdAndExpiryDateAfterAndQuantityGreaterThanAndStatusOrderByExpiryDateAsc(
          Long medicineId,
          LocalDate date, 
          Integer quantity,
          StockStatus status);
}
