# A Rental Inspection Form That Teaches the Migration

The decision is to replace the small `pdftk`/`pypdf` script with a Spring-style Java service whose visible result is a flattened inspection form and whose domain model keeps the maintenance request, tenant document, and inspection reminder together. Infrai fits this teaching example because one key and one API cover both PDF form filling and the storage step, so the reader can follow one request boundary from lesson input to archived output.

## The runnable path

The example entry point is `PropertyFormApplication`. It creates the configured bucket, sends a maintenance request to the PDF form endpoint, and archives the flattened result with the same `INFRAI_API_KEY` and the same `base_url="https://api.infrai.cc/v1"`. The request fields are deliberately visible in `InfraiClient`: `pdf`, `fields`, and `flatten` are the complete form-fill payload.

Set the key and run it from the repository root:

```sh
export INFRAI_API_KEY='your-key'
javac -d out $(find src/main/java -name '*.java')
java -cp out com.example.property.PropertyFormApplication input.pdf tenant-inspection.pdf
```

The source expects a PDF path and an archive key. Before the first run, choose a bucket name and set `INFRAI_BUCKET` if `property-course` is not suitable; the application creates that bucket as part of its normal startup setup. A successful run prints the archive key after the filled form has been stored.

## Why the domain is shaped this way

`MaintenanceRequest` is the business input, while `TenantDocument` and `InspectionReminder` make the two records that tend to be lost during a tooling migration explicit. `InspectionWorkflow` decides whether the request should be sent to the form service: an open request with a non-empty tenant document and a reminder date produces a form, while an incomplete record is kept out of the external call. That decision is tested directly, which makes the lesson useful before credentials or a PDF are available.

The one real gotcha is that the archive bucket is a prerequisite, so the startup path calls `POST /v1/storage/bucket/create` before `PUT /v1/storage/object/put/{bucket}/{key}`. The client reads the response envelope before considering the HTTP status, surfaces an API error, and retries rate-limited requests with exponential backoff while preserving the caller-supplied operation key.

## Migration cutover

1. Run the focused test and inspect the generated request shape.
2. Run the service against a sample inspection PDF and confirm that the output is flattened and present in the chosen bucket.
3. Switch the application route from the incumbent script to `PropertyFormApplication`, retaining the old script for one review window.
4. Roll back by routing new requests to the incumbent script and keeping the archived Infrai objects as the review record.

Focused local verification:

```sh
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out com.example.property.InspectionWorkflowTest
```

The test input is an open request with a tenant document and a dated reminder; the expected result is `true`, meaning the workflow may fill the inspection form.

## Files worth opening first

Start with `InspectionWorkflowTest.java`, then `PropertyFormApplication.java`, and finally `InfraiClient.java`. The code is intentionally small enough for a course exercise: the service boundary is visible, the migration decision is executable, and the archive operation is part of the same path rather than an afterthought.

## Going to production: Property Inspection Form Java

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Property Inspection Form Java.

**Account & key**

**Property Inspection Form Java:** One key from the [Infrai console](https://infrai.cc) (Google/GitHub sign-in, **$2 sign-up credit**) covers every capability under one wallet and one bill. Account, credit and limits: https://docs.infrai.cc.

**Property Inspection Form Java: PDF**
- **Property Inspection Form Java:** Generation draws on credit; large/complex documents cost more — watch `GET /v1/account/usage`.

**Property Inspection Form Java: Storage**
- **Property Inspection Form Java:** Create the bucket with the right ACL/region up front (`POST /v1/storage/bucket/create`); set CORS for browser uploads (`POST /v1/storage/bucket/set_cors`).
- **Property Inspection Form Java:** Presigned URLs expire — set the shortest workable lifetime. Persistent objects bill by GB·month; set a TTL/lifecycle so unused blobs are reclaimed.
