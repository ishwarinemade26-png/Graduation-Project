package com.hms.pharmacy.dto;

import java.time.LocalDate;

import com.hms.pharmacy.entity.Medicine;
import com.hms.pharmacy.entity.MedicineInventory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicineInventoryDTO {
    private Long id;
    private Long medicineId;
    private String batchNo;
    private Integer quantity;
    private LocalDate addedDate;
    private LocalDate expiryDate;
    private Integer initialQuantity;
    private StockStatus status;

    public MedicineInventory toEntity(){
        return new MedicineInventory(id, new Medicine(medicineId), batchNo, quantity,addedDate, expiryDate, initialQuantity, status);
    }
}
