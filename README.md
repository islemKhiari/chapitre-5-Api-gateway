# Microservices AWD – ESPRIT 2026-2027
 
Projet microservices avec Spring Boot, Eureka, Gateway et OpenFeign.
 
| Service | Port |
|---|---|
| Eureka Server | 8761 |
| candidat | 8081 |
| job | 8082 |
| candidature | 8083 |
 
---
 
## Atelier : Gateway
 
La Gateway est enregistrée dans Eureka avec les autres microservices.
 
<img width="1392" height="273" alt="Gateway dans Eureka" src="https://github.com/user-attachments/assets/ac66a2ff-1fb7-47fc-91b6-179349dfac81" />
### Routage statique
 
Appel du microservice candidat à travers la Gateway avec une route statique.
 
<img width="455" height="182" alt="Routage statique 1" src="https://github.com/user-attachments/assets/b156c861-dd5c-486f-8364-fae6c29e901f" />
Appel du microservice job à travers la Gateway avec une route statique.
 
<img width="458" height="167" alt="Routage statique 2" src="https://github.com/user-attachments/assets/5aa02cb6-6dd7-4d8c-8d46-f2026954f1fe" />
### Routage dynamique
 
Appel du microservice candidat par son nom Eureka.
 
<img width="502" height="172" alt="Routage dynamique 1" src="https://github.com/user-attachments/assets/1aeb4a4d-9916-46cf-a3d3-ff412910fa36" />
Appel du microservice job par son nom Eureka.
 
<img width="465" height="162" alt="Routage dynamique 2" src="https://github.com/user-attachments/assets/7619c8e8-de68-4dbe-bef2-3c7b7e655d87" />
---
 
## Atelier 3 : Communication synchrone
 
Le microservice candidature appelle candidat et job avec OpenFeign, par leur nom Eureka, sans URL en dur.
 
Dashboard Eureka avec les trois services CANDIDAT, JOB et CANDITATURE.
 
<img width="1387" height="323" alt="Dashboard Eureka" src="https://github.com/user-attachments/assets/c60bf239-8ee7-4191-995f-77431c385784" />
POST réussi : le candidat 1 postule au job 1, la candidature est créée (201).
 
<img width="796" height="462" alt="POST 201" src="https://github.com/user-attachments/assets/d0edfb85-a8f8-400b-8282-cd7939881d78" />
Le même candidat postule une deuxième fois au même job : la candidature est refusée (409).
 
<img width="677" height="465" alt="POST 409" src="https://github.com/user-attachments/assets/11d1aee3-4f11-4d39-93fd-540d9e40b12d" />
---
 
## Bonus
 
Lancement de deux instances de candidat : CandidatApplication (port 8081) et Candidat 8091.
 
<img width="757" height="210" alt="Deux instances candidat" src="https://github.com/user-attachments/assets/97c4c651-f888-4e47-8000-ea25bd26fd06" />
---

## Lancement
 
1. MySQL (port 3307) avec la base `job_db`
2. Eureka Server
3. candidat et job
4. candidature
Swagger candidature : http://localhost:8083/swagger-ui.html
 
