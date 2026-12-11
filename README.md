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
 OUTPUT 1 :
 <img width="1915" height="1030" alt="Screenshot 2026-12-11 150459" src="https://github.com/user-attachments/assets/a960bc2f-bd3b-40b6-a757-d7ba7049f1a4" />
 OUTPUT 2 :
 <img width="1912" height="1028" alt="Screenshot 2026-12-11 150435" src="https://github.com/user-attachments/assets/389bfee4-3ba2-42ed-9a6c-215167e39e87" />
 OUTUT 3 :
 <img width="1911" height="1021" alt="Screenshot 2026-12-11 150407" src="https://github.com/user-attachments/assets/11454a59-6459-4ba4-8022-ee4e16c8fc40" />
 
 DEP LINK :
 https://hostel-management-kygw.onrender.com
