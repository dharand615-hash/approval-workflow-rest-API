# Approval Workflow REST API (No Login / No JWT)

Java 21, Spring Boot 3.5.7, Spring Data MongoDB. No Spring Security dependency is included.

## Important
`X-User-Id` is only a workflow demonstration header, **not authentication**. Anyone who can reach this API can submit another user's ID. Do not deploy this version as a real security boundary.

## Run
1. Start MongoDB: `docker compose up -d`
2. Import your provided Extended JSON files (if available):
   ```bash
   mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=users --jsonArray --file=sample-data/users.json
   mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=requests --jsonArray --file=sample-data/requests.json
   ```
3. Run: `mvn spring-boot:run`
4. Swagger: http://localhost:8080/swagger-ui/index.html

The source package is `com.example.approval`. Add the original `users.json` and `requests.json` to `sample-data/` before importing. Those source data files were not included in the text supplied for ZIP creation, so this archive does not fabricate the 7-user/13-request dataset.

## API overview
- `/api/users`: create, list, view, update and activate/deactivate users.
- `/api/requests`: create, update, view, search, submit, assign, approve, reject, escalate, close, archive and soft-delete requests.
- Every `/api/requests` endpoint requires `X-User-Id`.
