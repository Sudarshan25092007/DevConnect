# DevConnect API — Postman & Live Endpoint Verification Responses

- **Base URL:** `http://localhost:8080`
- **Database:** Supabase PostgreSQL (Session Pooler)
- **Postman Collection:** [DevConnect API](postman/collections/DevConnect%20API)
- **Postman Environment:** [Local DevConnect.environment.yaml](postman/environments/Local%20DevConnect.environment.yaml)

## 1. Health & Status

### 1.1 Health Check
- **Request:** `GET http://localhost:8080/health`
- **Status:** `200`
- **Response Body:**
```json
DevConnect Application is LIVE and HEALTHY!!!
```

### 1.2 Application Status
- **Request:** `GET http://localhost:8080/api/v1/status`
- **Status:** `200`
- **Response Body:**
```json
{
    "Status":  "Live and Healthy",
    "Version : ":  "1.0.0",
    "Application : ":  "DevConnect",
    "DateTime":  "2026-12-18T13:35:38.5790849"
}
```

## 2. Developer Module (/api/v1/developers)

### 2.1 Create Developer 1
- **Request:** `POST http://localhost:8080/api/v1/developers`
- **Request Body:**
```json
{
  "name": "Darshan Patil",
  "email": "darshan.patil@devconnect.io",
  "phoneNumber": "+919876543210",
  "bio": "Full Stack Developer",
  "linkedInUrl": "https://linkedin.com/in/darshan",
  "githubUrl": "https://github.com/Sudarshan25092007",
  "yearsOfExperience": 2.5,
  "skills": ["Java", "Spring Boot", "PostgreSQL"]
}
```
- **Status:** `201`
- **Response Body:**
```json
{
    "activeProjectCount":  0,
    "bio":  "Full Stack Developer",
    "createdAt":  "2026-12-18T13:35:39.3894875",
    "email":  "darshan.patil@devconnect.io",
    "githubUrl":  "https://github.com/Sudarshan25092007",
    "id":  5,
    "linkedinUrl":  "https://linkedin.com/in/darshan",
    "name":  "Darshan Patil",
    "skills":  [
                   "Java",
                   "PostgreSQL",
                   "Spring Boot"
               ],
    "updatedAt":  "2026-12-18T13:35:39.3894875",
    "yearsOfExperience":  2.5
}
```

### 2.2 Duplicate Developer Conflict
- **Request:** `POST http://localhost:8080/api/v1/developers`
- **Request Body:**
```json
{
  "name": "Darshan Patil",
  "email": "darshan.patil@devconnect.io",
  "phoneNumber": "+919876543210",
  "bio": "Full Stack Developer",
  "linkedInUrl": "https://linkedin.com/in/darshan",
  "githubUrl": "https://github.com/Sudarshan25092007",
  "yearsOfExperience": 2.5,
  "skills": ["Java", "Spring Boot", "PostgreSQL"]
}
```
- **Status:** `409`
- **Response Body:** *(empty)*

### 2.3 Validation Failure (Invalid Phone Format)
- **Request:** `POST http://localhost:8080/api/v1/developers`
- **Request Body:**
```json
{
  "name": "Invalid Phone User",
  "email": "invalid.phone@devconnect.io",
  "phoneNumber": "9876543210",
  "bio": "Testing E.164 validation",
  "yearsOfExperience": 1.0
}
```
- **Status:** `400`
- **Response Body:**
```json
{
    "timestamp":  "2026-12-18T08:05:39.944Z",
    "status":  400,
    "error":  "Bad Request",
    "path":  "/api/v1/developers"
}
```

### 2.4 Create Developer 2
- **Request:** `POST http://localhost:8080/api/v1/developers`
- **Request Body:**
```json
{
  "name": "Alex Chen",
  "email": "alex.chen@devconnect.io",
  "phoneNumber": "+14155550101",
  "bio": "Frontend & Cloud Engineer",
  "yearsOfExperience": 4.0,
  "skills": ["React", "TypeScript", "Docker"]
}
```
- **Status:** `201`
- **Response Body:**
```json
{
    "activeProjectCount":  0,
    "bio":  "Frontend \u0026 Cloud Engineer",
    "createdAt":  "2026-12-18T13:35:40.3520663",
    "email":  "alex.chen@devconnect.io",
    "githubUrl":  null,
    "id":  6,
    "linkedinUrl":  null,
    "name":  "Alex Chen",
    "skills":  [
                   "Docker",
                   "React",
                   "TypeScript"
               ],
    "updatedAt":  "2026-12-18T13:35:40.3520663",
    "yearsOfExperience":  4.0
}
```

### 2.5 List All Developers
- **Request:** `GET http://localhost:8080/api/v1/developers`
- **Status:** `200`
- **Response Body:**
```json
[
    {
        "activeProjectCount":  0,
        "bio":  "hi",
        "createdAt":  "2026-12-08T11:55:01.894423",
        "email":  "test@gmail.com",
        "githubUrl":  "github.com",
        "id":  1,
        "linkedinUrl":  "https://localhost:8080/health",
        "name":  "test",
        "skills":  [

                   ],
        "updatedAt":  "2026-12-08T11:55:01.89542",
        "yearsOfExperience":  null
    },
    {
        "activeProjectCount":  0,
        "bio":  "hi",
        "createdAt":  "2026-12-08T11:56:28.265754",
        "email":  "test1@gmail.com",
        "githubUrl":  "github.com",
        "id":  2,
        "linkedinUrl":  "https://localhost:8080/health",
        "name":  "test1",
        "skills":  [

                   ],
        "updatedAt":  "2026-12-08T11:56:28.270276",
        "yearsOfExperience":  null
    },
    {
        "activeProjectCount":  0,
        "bio":  "Full Stack Developer",
        "createdAt":  "2026-12-18T13:35:39.389488",
        "email":  "darshan.patil@devconnect.io",
        "githubUrl":  "https://github.com/Sudarshan25092007",
        "id":  5,
        "linkedinUrl":  "https://linkedin.com/in/darshan",
        "name":  "Darshan Patil",
        "skills":  [
                       "Java",
                       "PostgreSQL",
                       "Spring Boot"
                   ],
        "updatedAt":  "2026-12-18T13:35:39.389488",
        "yearsOfExperience":  2.5
    },
    {
        "activeProjectCount":  0,
        "bio":  "Frontend \u0026 Cloud Engineer",
        "createdAt":  "2026-12-18T13:35:40.352066",
        "email":  "alex.chen@devconnect.io",
        "githubUrl":  null,
        "id":  6,
        "linkedinUrl":  null,
        "name":  "Alex Chen",
        "skills":  [
                       "Docker",
                       "React",
                       "TypeScript"
                   ],
        "updatedAt":  "2026-12-18T13:35:40.352066",
        "yearsOfExperience":  4.0
    }
]
```

### 2.6 Get Developer By ID
- **Request:** `GET http://localhost:8080/api/v1/developers/5`
- **Status:** `200`
- **Response Body:**
```json
{
    "activeProjectCount":  0,
    "bio":  "Full Stack Developer",
    "createdAt":  "2026-12-18T13:35:39.389488",
    "email":  "darshan.patil@devconnect.io",
    "githubUrl":  "https://github.com/Sudarshan25092007",
    "id":  5,
    "linkedinUrl":  "https://linkedin.com/in/darshan",
    "name":  "Darshan Patil",
    "skills":  [
                   "Java",
                   "PostgreSQL",
                   "Spring Boot"
               ],
    "updatedAt":  "2026-12-18T13:35:39.389488",
    "yearsOfExperience":  2.5
}
```

### 2.7 Get Unknown Developer ID
- **Request:** `GET http://localhost:8080/api/v1/developers/99999`
- **Status:** `404`
- **Response Body:**
```json
{
    "timestamp":  "2026-12-18T08:05:41.704Z",
    "status":  404,
    "error":  "Not Found",
    "path":  "/api/v1/developers/99999"
}
```

### 2.8 Search Developers By Matching Skill (postgresql)
- **Request:** `GET http://localhost:8080/api/v1/developers/search?skill=postgresql`
- **Status:** `200`
- **Response Body:**
```json
{
    "activeProjectCount":  0,
    "bio":  "Full Stack Developer",
    "createdAt":  "2026-12-18T13:35:39.389488",
    "email":  "darshan.patil@devconnect.io",
    "githubUrl":  "https://github.com/Sudarshan25092007",
    "id":  5,
    "linkedinUrl":  "https://linkedin.com/in/darshan",
    "name":  "Darshan Patil",
    "skills":  [
                   "Java",
                   "PostgreSQL",
                   "Spring Boot"
               ],
    "updatedAt":  "2026-12-18T13:35:39.389488",
    "yearsOfExperience":  2.5
}
```

### 2.9 Search Developers By Nonmatching Skill (rust)
- **Request:** `GET http://localhost:8080/api/v1/developers/search?skill=rust`
- **Status:** `404`
- **Response Body:** *(empty)*

### 2.10 Full Update Developer (PUT)
- **Request:** `PUT http://localhost:8080/api/v1/developers/5`
- **Request Body:**
```json
{
  "name": "Darshan H J",
  "email": "darshan.hj@devconnect.io",
  "phoneNumber": "+919876543210",
  "bio": "Senior Java Backend Developer",
  "githubUrl": "https://github.com/Sudarshan25092007",
  "yearsOfExperience": 3.0,
  "skills": ["Java", "Kubernetes"]
}
```
- **Status:** `200`
- **Response Body:**
```json
{
    "activeProjectCount":  0,
    "bio":  "Senior Java Backend Developer",
    "createdAt":  "2026-12-18T13:35:39.389488",
    "email":  "darshan.hj@devconnect.io",
    "githubUrl":  "https://github.com/Sudarshan25092007",
    "id":  5,
    "linkedinUrl":  null,
    "name":  "Darshan H J",
    "skills":  [
                   "Java",
                   "Kubernetes"
               ],
    "updatedAt":  "2026-12-18T13:35:42.7470672",
    "yearsOfExperience":  3.0
}
```

### 2.11 Partial Update Developer (PATCH - untouched & explicit null ignored)
- **Request:** `PATCH http://localhost:8080/api/v1/developers/5`
- **Request Body:**
```json
{
  "bio": "Principal Backend Architect",
  "name": null
}
```
- **Status:** `200`
- **Response Body:**
```json
{
    "activeProjectCount":  0,
    "bio":  "Principal Backend Architect",
    "createdAt":  "2026-12-18T13:35:39.389488",
    "email":  "darshan.hj@devconnect.io",
    "githubUrl":  "https://github.com/Sudarshan25092007",
    "id":  5,
    "linkedinUrl":  null,
    "name":  "Darshan H J",
    "skills":  [
                   "Java",
                   "Kubernetes"
               ],
    "updatedAt":  "2026-12-18T13:35:42.943014",
    "yearsOfExperience":  3.0
}
```

## 3. Project Module (/api/v1/projects)

### 3.1 Create Project 1
- **Request:** `POST http://localhost:8080/api/v1/projects`
- **Request Body:**
```json
{
  "projectTitle": "DevConnect Platform",
  "description": "Developer collaboration and project matching backend",
  "ownerId": 5,
  "githubUrl": "https://github.com/Sudarshan25092007/DevConnect",
  "techStack": ["Java", "Spring Boot", "PostgreSQL"],
  "members": [
    { "developerId": 6, "role": "CONTRIBUTOR" }
  ]
}
```
- **Status:** `201`
- **Response Body:**
```json
{
    "createdAt":  "2026-12-18T13:35:45.475641",
    "description":  "Developer collaboration and project matching backend",
    "githubUrl":  "https://github.com/Sudarshan25092007/DevConnect",
    "members":  [
                    {
                        "developerId":  6,
                        "developerName":  "Alex Chen",
                        "joinedAt":  "2026-12-18T13:35:45.5279579",
                        "role":  "CONTRIBUTOR"
                    }
                ],
    "ownerId":  5,
    "ownerName":  "Darshan H J",
    "projectId":  1,
    "projectTitle":  "DevConnect Platform",
    "techStack":  [
                      "Java",
                      "PostgreSQL",
                      "Spring Boot"
                  ]
}
```

### 3.2 Duplicate Project Conflict (Same Title + Owner)
- **Request:** `POST http://localhost:8080/api/v1/projects`
- **Request Body:**
```json
{
  "projectTitle": "DevConnect Platform",
  "description": "Developer collaboration and project matching backend",
  "ownerId": 5,
  "githubUrl": "https://github.com/Sudarshan25092007/DevConnect",
  "techStack": ["Java", "Spring Boot", "PostgreSQL"],
  "members": [
    { "developerId": 6, "role": "CONTRIBUTOR" }
  ]
}
```
- **Status:** `409`
- **Response Body:** *(empty)*

### 3.3 Create Project 2
- **Request:** `POST http://localhost:8080/api/v1/projects`
- **Request Body:**
```json
{
  "projectTitle": "DevConnect Web UI",
  "description": "React frontend for DevConnect",
  "ownerId": 6,
  "techStack": ["React", "TypeScript"]
}
```
- **Status:** `201`
- **Response Body:**
```json
{
    "createdAt":  "2026-12-18T13:35:46.7196486",
    "description":  "React frontend for DevConnect",
    "githubUrl":  null,
    "members":  [

                ],
    "ownerId":  6,
    "ownerName":  "Alex Chen",
    "projectId":  2,
    "projectTitle":  "DevConnect Web UI",
    "techStack":  [
                      "React",
                      "TypeScript"
                  ]
}
```

### 3.4 List All Projects
- **Request:** `GET http://localhost:8080/api/v1/projects`
- **Status:** `200`
- **Response Body:**
```json
[
    {
        "createdAt":  "2026-12-18T13:35:45.475641",
        "description":  "Developer collaboration and project matching backend",
        "githubUrl":  "https://github.com/Sudarshan25092007/DevConnect",
        "members":  [
                        {
                            "developerId":  6,
                            "developerName":  "Alex Chen",
                            "joinedAt":  "2026-12-18T13:35:45.527958",
                            "role":  "CONTRIBUTOR"
                        }
                    ],
        "ownerId":  5,
        "ownerName":  "Darshan H J",
        "projectId":  1,
        "projectTitle":  "DevConnect Platform",
        "techStack":  [
                          "Java",
                          "PostgreSQL",
                          "Spring Boot"
                      ]
    },
    {
        "createdAt":  "2026-12-18T13:35:46.719649",
        "description":  "React frontend for DevConnect",
        "githubUrl":  null,
        "members":  [

                    ],
        "ownerId":  6,
        "ownerName":  "Alex Chen",
        "projectId":  2,
        "projectTitle":  "DevConnect Web UI",
        "techStack":  [
                          "React",
                          "TypeScript"
                      ]
    }
]
```

### 3.5 Get Project By ID
- **Request:** `GET http://localhost:8080/api/v1/projects/1`
- **Status:** `200`
- **Response Body:**
```json
{
    "createdAt":  "2026-12-18T13:35:45.475641",
    "description":  "Developer collaboration and project matching backend",
    "githubUrl":  "https://github.com/Sudarshan25092007/DevConnect",
    "members":  [
                    {
                        "developerId":  6,
                        "developerName":  "Alex Chen",
                        "joinedAt":  "2026-12-18T13:35:45.527958",
                        "role":  "CONTRIBUTOR"
                    }
                ],
    "ownerId":  5,
    "ownerName":  "Darshan H J",
    "projectId":  1,
    "projectTitle":  "DevConnect Platform",
    "techStack":  [
                      "Java",
                      "PostgreSQL",
                      "Spring Boot"
                  ]
}
```

### 3.6 Get Unknown Project ID
- **Request:** `GET http://localhost:8080/api/v1/projects/99999`
- **Status:** `404`
- **Response Body:**
```json
{
    "timestamp":  "2026-12-18T08:05:48.219Z",
    "status":  404,
    "error":  "Not Found",
    "path":  "/api/v1/projects/99999"
}
```

### 3.7 Search Projects By Matching Skill (java)
- **Request:** `GET http://localhost:8080/api/v1/projects/search?skill=java`
- **Status:** `200`
- **Response Body:**
```json
{
    "createdAt":  "2026-12-18T13:35:45.475641",
    "description":  "Developer collaboration and project matching backend",
    "githubUrl":  "https://github.com/Sudarshan25092007/DevConnect",
    "members":  [
                    {
                        "developerId":  6,
                        "developerName":  "Alex Chen",
                        "joinedAt":  "2026-12-18T13:35:45.527958",
                        "role":  "CONTRIBUTOR"
                    }
                ],
    "ownerId":  5,
    "ownerName":  "Darshan H J",
    "projectId":  1,
    "projectTitle":  "DevConnect Platform",
    "techStack":  [
                      "Java",
                      "PostgreSQL",
                      "Spring Boot"
                  ]
}
```

### 3.8 Search Projects By Nonmatching Skill (elixir)
- **Request:** `GET http://localhost:8080/api/v1/projects/search?skill=elixir`
- **Status:** `404`
- **Response Body:** *(empty)*

### 3.9 Get Projects By Developer ID (Owner + Member)
- **Request:** `GET http://localhost:8080/api/v1/projects/developers/6`
- **Status:** `200`
- **Response Body:**
```json
[
    {
        "createdAt":  "2026-12-18T13:35:45.475641",
        "description":  "Developer collaboration and project matching backend",
        "githubUrl":  "https://github.com/Sudarshan25092007/DevConnect",
        "members":  [
                        {
                            "developerId":  6,
                            "developerName":  "Alex Chen",
                            "joinedAt":  "2026-12-18T13:35:45.527958",
                            "role":  "CONTRIBUTOR"
                        }
                    ],
        "ownerId":  5,
        "ownerName":  "Darshan H J",
        "projectId":  1,
        "projectTitle":  "DevConnect Platform",
        "techStack":  [
                          "Java",
                          "PostgreSQL",
                          "Spring Boot"
                      ]
    },
    {
        "createdAt":  "2026-12-18T13:35:46.719649",
        "description":  "React frontend for DevConnect",
        "githubUrl":  null,
        "members":  [

                    ],
        "ownerId":  6,
        "ownerName":  "Alex Chen",
        "projectId":  2,
        "projectTitle":  "DevConnect Web UI",
        "techStack":  [
                          "React",
                          "TypeScript"
                      ]
    }
]
```

### 3.10 Get Projects By Unknown Developer ID
- **Request:** `GET http://localhost:8080/api/v1/projects/developers/99999`
- **Status:** `404`
- **Response Body:**
```json
{
    "timestamp":  "2026-12-18T08:05:49.388Z",
    "status":  404,
    "error":  "Not Found",
    "path":  "/api/v1/projects/developers/99999"
}
```

### 3.11 Full Update Project (PUT)
- **Request:** `PUT http://localhost:8080/api/v1/projects/1`
- **Request Body:**
```json
{
  "projectTitle": "DevConnect Core API",
  "description": "Updated Spring Boot and PostgreSQL API",
  "ownerId": 5,
  "githubUrl": "https://github.com/Sudarshan25092007/DevConnect",
  "techStack": ["Java", "PostgreSQL", "Docker"],
  "members": [
    { "developerId": 6, "role": "ADMIN" }
  ]
}
```
- **Status:** `200`
- **Response Body:**
```json
{
    "createdAt":  "2026-12-18T13:35:45.475641",
    "description":  "Updated Spring Boot and PostgreSQL API",
    "githubUrl":  "https://github.com/Sudarshan25092007/DevConnect",
    "members":  [
                    {
                        "developerId":  6,
                        "developerName":  "Alex Chen",
                        "joinedAt":  "2026-12-18T13:35:50.2759084",
                        "role":  "ADMIN"
                    }
                ],
    "ownerId":  5,
    "ownerName":  "Darshan H J",
    "projectId":  1,
    "projectTitle":  "DevConnect Core API",
    "techStack":  [
                      "Docker",
                      "Java",
                      "PostgreSQL"
                  ]
}
```

### 3.12 Partial Update Project (PATCH - untouched & explicit null ignored)
- **Request:** `PATCH http://localhost:8080/api/v1/projects/1`
- **Request Body:**
```json
{
  "description": "Patched production-ready description",
  "projectTitle": null
}
```
- **Status:** `200`
- **Response Body:**
```json
{
    "createdAt":  "2026-12-18T13:35:45.475641",
    "description":  "Patched production-ready description",
    "githubUrl":  "https://github.com/Sudarshan25092007/DevConnect",
    "members":  [
                    {
                        "developerId":  6,
                        "developerName":  "Alex Chen",
                        "joinedAt":  "2026-12-18T13:35:50.275908",
                        "role":  "ADMIN"
                    }
                ],
    "ownerId":  5,
    "ownerName":  "Darshan H J",
    "projectId":  1,
    "projectTitle":  "DevConnect Core API",
    "techStack":  [
                      "Docker",
                      "Java",
                      "PostgreSQL"
                  ]
}
```


## 4. Persistence Across Application Restart

Verified by starting a fresh JVM instance (`.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"`) connected to the same Supabase PostgreSQL database after all create/update/patch operations above:

### 4.1 List Developers After Restart
- **Request:** `GET http://localhost:8081/api/v1/developers`
- **Status:** `200`
- **Observed Result:** All 4 developers returned from Supabase, including Developer `5` (`Darshan H J`, `bio: "Principal Backend Architect"`, `skills: ["Java", "Kubernetes"]`, `activeProjectCount: 1`) and Developer `6` (`Alex Chen`, `skills: ["Docker", "React", "TypeScript"]`, `activeProjectCount: 1`).

### 4.2 List Projects After Restart
- **Request:** `GET http://localhost:8081/api/v1/projects`
- **Status:** `200`
- **Observed Result:** Both projects returned from Supabase, including Project `1` (`DevConnect Core API`, `description: "Patched production-ready description"`, `techStack: ["Docker", "Java", "PostgreSQL"]`, member `Alex Chen` with role `ADMIN`) and Project `2` (`DevConnect Web UI`, `ownerId: 6`, `techStack: ["React", "TypeScript"]`).
