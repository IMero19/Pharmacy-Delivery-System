
package com.mycompany.pharmacy;

import java.util.List;

public class Inventory {
    private List<Medicine> medicines;

    public Inventory(List<Medicine> medicines) {
        this.medicines = medicines;
    }

    public List<Medicine> getAllMedicines() { return medicines; }
}
