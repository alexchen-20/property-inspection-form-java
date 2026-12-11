package com.example.property;

import java.time.LocalDate;

public final class InspectionWorkflowTest {
    public static void main(String[] args) {
        MaintenanceRequest request = new MaintenanceRequest("r1", "Broken lock", "OPEN");
        TenantDocument document = new TenantDocument("d1", "Ari");
        InspectionReminder reminder = new InspectionReminder(LocalDate.of(2026, 11, 1));
        if (!InspectionWorkflow.canFill(request, document, reminder)) throw new AssertionError("complete request should fill");
        if (InspectionWorkflow.canFill(new MaintenanceRequest("r2", "Broken lock", "CLOSED"), document, reminder)) {
            throw new AssertionError("closed request must stay out of the form call");
        }
        System.out.println("InspectionWorkflowTest passed");
    }
}
