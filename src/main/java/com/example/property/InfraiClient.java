package com.example.property;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class InfraiClient {
    private final HttpClient http = HttpClient.newHttpClient();
    private final String key;
    private final String baseUrl;

    public InfraiClient(String key, String baseUrl) {
        this.key = key;
        this.baseUrl = baseUrl;
    }

    public void createBucket(String bucket) throws IOException, InterruptedException {
        request("POST", "/v1/storage/bucket/create", "{\"name\":\"" + json(bucket) + "\"}", "bucket-create");
    }

    public String fillForm(String pdfBase64, String requestId, String tenant, String reminder)
            throws IOException, InterruptedException {
        String body = "{\"pdf\":\"" + pdfBase64 + "\",\"fields\":{\"request_id\":\""
                + json(requestId) + "\",\"tenant_name\":\"" + json(tenant)
                + "\",\"inspection_date\":\"" + json(reminder)
                + "\"},\"flatten\":true}";
        return request("POST", "/v1/pdf/form/fill", body, requestId);
    }

    public void archive(String bucket, String objectKey, String flattenedPdfBase64)
            throws IOException, InterruptedException {
        String body = "{\"data_base64\":\"" + flattenedPdfBase64 + "\"}";
        request("PUT", "/v1/storage/object/put/" + jsonPath(bucket) + "/" + jsonPath(objectKey), body, objectKey);
    }

    public void deleteObject(String bucket, String objectKey) throws IOException, InterruptedException {
        request("DELETE", "/v1/storage/object/delete/" + jsonPath(bucket) + "/" + jsonPath(objectKey), "{}", objectKey + "-delete");
    }

    public void deleteBucket(String bucket) throws IOException, InterruptedException {
        request("DELETE", "/v1/storage/bucket/delete/" + jsonPath(bucket), "{}", bucket + "-delete");
    }

    private String request(String method, String path, String body, String operation)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .header("Idempotency-Key", operation)
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build();
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (envelope.contains("\"ok\":false")) throw new IOException("Infrai request rejected: " + envelope);
            if (response.statusCode() != 429) return envelope;
            Thread.sleep((long) Math.pow(2, attempt) * 500L);
        }
        throw new IOException("Infrai request was rate limited");
    }

    private static String json(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
    private static String jsonPath(String value) { return value.replace("/", "%2F"); }
    public static String encode(byte[] bytes) { return Base64.getEncoder().encodeToString(bytes); }
}
