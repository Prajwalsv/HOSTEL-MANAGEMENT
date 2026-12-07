# Hostel Management System REST API (Spring Boot 3, Java 17, MySQL)

Run:  mvn spring-boot:run   (edit DB user/password in src/main/resources/application.properties)

Base URL: http://localhost:8080/api/v1/hostelstudents

| Operation      | Method | Path                      | Status |
|----------------|--------|---------------------------|--------|
| StudentAdd     | POST   | /                         | 201    |
| StudentDisplay | GET    | /                         | 200    |
| StudentGetById | GET    | /{id}                     | 200    |
| StudentUpdate  | PUT    | /{id}                     | 200    |
| StudentDelete  | DELETE | /{id}                     | 204    |
| Rep: Pending   | GET    | /reports/pendingfees      | 200    |
| Rep: Room      | GET    | /reports/room?roomNo=A-101| 200    |
| Rep: DateRange | GET    | /reports/admissions?start=2025-01-01&end=2025-12-31 | 200 |

Sample POST body:
{ "studentName":"Ravi Kumar","roomNumber":"A-101","admissionDate":"2025-06-01","totalFees":50000.00,"feesPaid":20000.00 }
