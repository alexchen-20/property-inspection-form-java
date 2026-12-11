package com.example.property;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

public final class PropertyFormApplication {
    private PropertyFormApplication() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("usage: PropertyFormApplication <pdf> <archive-key>");
        String apiKey = System.getenv("INFRAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        String bucket = System.getenv().getOrDefault("INFRAI_BUCKET", "property-course");
        MaintenanceRequest request = new MaintenanceRequest("maintenance-101", "Leaking kitchen tap", "OPEN");
        TenantDocument document = new TenantDocument("tenant-44", "Mina Chen");
        InspectionReminder reminder = new InspectionReminder(LocalDate.now().plusDays(7));
        if (!InspectionWorkflow.canFill(request, document, reminder)) throw new IllegalStateException("inspection is incomplete");
        String base_url="https://api.infrai.cc/v1";
        InfraiClient client = new InfraiClient(apiKey, base_url);
        client.createBucket(bucket);
        try {
            String filled = client.fillForm(InfraiClient.encode(Files.readAllBytes(Path.of(args[0]))), request.id(), document.tenantName(), reminder.dueDate().toString());
            client.archive(bucket, args[1], filled);
            System.out.println("Archived flattened inspection form as " + args[1]);
        } finally {
            client.deleteObject(bucket, args[1]);
            client.deleteBucket(bucket);
        }
    }
}
