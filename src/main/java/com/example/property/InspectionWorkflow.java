package com.example.property;

public final class InspectionWorkflow {
    private InspectionWorkflow() {}

    public static boolean canFill(MaintenanceRequest request, TenantDocument document,
                                  InspectionReminder reminder) {
        return request != null && document != null && reminder != null
                && "OPEN".equals(request.status())
                && !document.documentId().isBlank()
                && reminder.dueDate() != null;
    }
}
