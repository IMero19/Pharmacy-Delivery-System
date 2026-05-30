
package com.mycompany.pharmacy;

public class Prescription {
    private int prescriptionId;
    private String status;
    private String details;
    private String image;

    public Prescription(int prescriptionId, String status, String details, String image) {
        this.prescriptionId = prescriptionId;
        this.status = status;
        this.details = details;
        this.image = image;
    }

    public int getPrescriptionId() { return prescriptionId; }
    public String getStatus() { return status; }
    public String getDetails() { return details; }
    public String getImage() { return image; }

    public void updateStatus(String status) { this.status = status; }

    public boolean validatePrescription() {
        boolean valid = details != null && !details.isBlank() && image != null && !image.isBlank();
        status = valid ? "APPROVED" : "REJECTED";
        return valid;
    }
}
