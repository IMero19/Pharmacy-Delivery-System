
package com.mycompany.pharmacy;

import java.util.ArrayList;
import java.util.List;

public class InventoryController {
    private Inventory inventory;

    public InventoryController() {
        this.inventory = new Inventory(DatabaseManager.getAllMedicines());
    }

    public List<Medicine> search(String keyword) {
        if (!validateKeyword(keyword)) {
            return new ArrayList<>();
        }
        return getMatchingMedicines(keyword);
    }

    public boolean validateKeyword(String keyword) {
        return keyword != null && !keyword.trim().isEmpty();
    }

    public List<Medicine> getMatchingMedicines(String keyword) {
        return DatabaseManager.searchMedicines(keyword);
    }

    public List<Medicine> retrieveMedicines() {
        return DatabaseManager.getAllMedicines();
    }

    public List<Medicine> getMedicineList() {
        return retrieveMedicines();
    }

    public boolean addMedicine(Medicine data) {
        if (!validateData(data)) return false;
        return DatabaseManager.addMedicine(
                data.getName(), data.getDescription(), data.getQuantity(), data.getPrice(), data.isRequiresPrescription());
    }

    public boolean updateMedicine(Medicine data) {
        if (!validateData(data)) return false;
        return DatabaseManager.updateMedicine(
                data.getMedicineId(), data.getName(), data.getDescription(), data.getQuantity(), data.getPrice(), data.isRequiresPrescription());
    }

    public boolean deleteMedicine(int id) {
        return checkDeleteAllowed(id) && DatabaseManager.deleteMedicine(id);
    }

    public boolean validateData(Medicine data) {
        return data != null && data.getName() != null && !data.getName().isBlank() && data.getPrice() > 0 && data.getQuantity() >= 0;
    }

    public boolean checkDeleteAllowed(int id) {
        return true;
    }
}
