
package com.mycompany.pharmacy;

import java.util.List;

public class PrescriptionController {
    private List<Prescription> prescriptions;
    private Prescription selectedPrescription;

    public PrescriptionController() {
        prescriptions = DatabaseManager.getPendingPrescriptions();
    }

    public List<Prescription> requestPendingPrescriptions() {
        prescriptions = DatabaseManager.getPendingPrescriptions();
        return prescriptions;
    }

    public Prescription openPrescription(int id) {
        return requestPendingPrescriptions().stream().filter(p -> p.getPrescriptionId() == id).findFirst().orElse(null);
    }

    public void reviewPrescription(Prescription presc) {
        selectedPrescription = presc;
    }

    public boolean approvePrescription(Prescription presc) {
        if (presc == null) return false;
        return DatabaseManager.updatePrescriptionStatus(presc.getPrescriptionId(), "APPROVED");
    }

    public boolean rejectPrescription(Prescription presc) {
        if (presc == null) return false;
        return DatabaseManager.updatePrescriptionStatus(presc.getPrescriptionId(), "REJECTED");
    }

    public boolean requestResubmission(Prescription presc) {
        if (presc == null) return false;
        return DatabaseManager.updatePrescriptionStatus(presc.getPrescriptionId(), "RESUBMISSION_REQUESTED");
    }

    public boolean validatePrescription(Prescription presc) {
        return presc != null && presc.validatePrescription();
    }
}
