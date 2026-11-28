# Library Management System – Spring Boot REST API

## 📌 Overview
This project is a **backend REST API** built with **Spring Boot 3.5.x** and **Java 21**.  
It provides a complete system for **library management**, allowing CRUD operations on books, authors, users, and loans.

The application uses:
- **Spring Data JPA** for persistence
- **Spring Security + JWT** for authentication and authorization
- **Role-based access control**
- **Stateless sessions** using JWT tokens

---

## 🚀 Features
- User authentication with JWT
- Role-based authorization (ADMIN / USER)
- CRUD operations for:
    - Books
    - Authors
    - Users
    - Loans
- Book availability tracking
- Multiple loan creation
- User penalization
- RESTful API design

---

## 🛠️ Technologies
- Java `21`
- Spring Boot `3.5.3`
- Spring Web (REST)
- Spring Data JPA
- Spring Security
- JWT (JJWT `0.12.6`)
- Hibernate / Jakarta Validation
- MySQL Connector/J
- Lombok (optional)
- Maven (with `mvnw` wrapper)

---

## 📋 Prerequisites
- JDK `21`
- MySQL (or compatible RDBMS)
- Linux / macOS / Windows terminal
- Git

---

## ⚙️ Installation

### 1. Clone the repository
```bash
git clone <repo-url>
cd my-Library-In-Spring
```
# Configure the database


src/main/resources/application.properties

Configure:
- spring.datasource.url
- spring.datasource.username
- spring.datasource.password
- JWT secret and expiration values

⚠️ It is recommended to externalize sensitive values using environment variables.

---

# Build the project

```bash
./mvnw clean package
```
## Run the application
### Development mode

``` bash
./mvnw spring-boot:run
```

### Run packaged JAR

``` bash
java -jar target/my-Library-In-Spring-0.0.1-SNAPSHOT.jar
```
# ▶️ Usage Guide
Once the application is running, you can interact with the API using Postman or curl.

All secured endpoints require a JWT token sent in the Authorization header.

# 🔐 Authentication
## Login
Send a POST request to:


POST /api/auth/login
Request body:

``` json
{
  "username": "admin",
  "password": "admin123"
}
```
On successful authentication, a JWT token will be returned.

# Authorization Header
``` bash
Authorization: Bearer <your-jwt-token>
```
# 🔑 API Endpoints (ADMIN role)
## 📚 Books Management
- GET /api/books – Get all books 
  - example of output:
    ````json
    [  
      {
        "id": 3,
        "title": "One Hundred Years of Solitude",
        "authorName": "Gabriel García Márquez",
        "authorId": 1,
        "gender": "Magical realism",
        "availableCopies": 10,
        "totalCopies": 120,
        "available": true
      },
      {
        "id": 5,
        "title": "Harry Potter and the Philosopher's Stone",
        "authorName": "J.K. Rowling",
        "authorId": 2,
        "gender": "Fantasy",
        "availableCopies": 80,
        "totalCopies": 100,
        "available": true
      }
    ]
    ````

- POST /api/books – Create a new book
    - example of input:
        ````json
       {  
          "title": "Harry Potter and the Chamber of Secrets.",
          "authorId": 2,
          "gender": "Fantasy",
          "stock": 120,
          "yearOfPublication": 1997,
          "editorial": "Salamander Editions"
       }
       ````
    - example of output:
         ````json
        {
          "id": 6,
          "title": "Harry Potter and the Chamber of Secrets.",
          "authorName": "J.K. Rowling",
          "authorId": 2,
          "gender": "Fantasy",
          "availableCopies": 120,
          "totalCopies": 120,
          "available": true
        }
       ````
- GET /api/books/{id} – Get book by ID
    - example of output with id 3:
        ````json
        {
         "id": 3,
         "title": "One Hundred Years of Solitude",
         "authorName": "Gabriel García Márquez",
         "authorId": 1,
         "gender": "Magical realism",
         "availableCopies": 1,
         "totalCopies": 100,
         "available": true
       }
        ````
- PUT /api/books/{id} – Update book by ID
    - Example of input with id 5:
      ````json
       {
        "title": "Harry Potter and the Philosopher's Stone - Special Edition",
        "authorId": 2,
        "gender": "Fantasy",
        "stock": 100,
        "yearOfPublication": 1997,
        "editorial": "Bloomsbury"
       }
      ````
    - Example of output:
      ````json
       {
         "id": 5,
         "title": "Harry Potter y la piedra filosofal -Special Edicion",
         "authorName": "J.K. Rowling",
         "authorId": 2,
         "gender": "Fantasía",
         "availableCopies": 80,
         "totalCopies": 100,
         "available": true
       }  
       ````
- DELETE /api/books/{id} – Delete book by ID only if the book is not on loan
    - example of output with id 5:
      ````json
      true
      ````
    
- GET /api/books/isAvailable – Get available books
  - example of output:
      ````json
    [
      {
        "id": 3,
        "title": "One Hundred Years of Solitude",
        "authorName": "Gabriel García Márquez",
        "authorId": 1,
        "gender": "Magical realism",
        "availableCopies": 1,
        "totalCopies": 100,
        "available": true
      },
      {
        "id": 5,
        "title": "Harry Potter y la piedra filosofal -Special Edicion",
        "authorName": "J.K. Rowling",
        "authorId": 2,
        "gender": "Fantasía",
        "availableCopies": 80,
        "totalCopies": 100,
        "available": true
      }
    ] 
      ````
- GET /api/books/isNotAvailable – Get unavailable books
  - example of output:
     ````json
      [
        {
          "id": 6,
          "title": "Harry Potter y la cámara secreta.",
          "authorName": "J.K. Rowling",
          "authorId": 2,
          "gender": "Fantasía",
          "availableCopies": 100,
          "totalCopies": 100,
          "available": true
        }
      ]
      ````

- GET /api/books/gender/{gender} – Get books by gender
    - example of output with gender "Fantasía":
      ````json
        [
          { 
           "id": 5,
           "title": "Harry Potter y la piedra filosofal -Special Edicion",
           "authorName": "J.K. Rowling",
           "authorId": 2,
           "gender": "Fantasía",
           "availableCopies": 80,
           "totalCopies": 100,
           "available": true
         },
         {
          "id": 6,
          "title": "Harry Potter y la cámara secreta.",
          "authorName": "J.K. Rowling",
          "authorId": 2,
          "gender": "Fantasía",
          "availableCopies": 100,
          "totalCopies": 100,
          "available": true
           }
        ]
       ````
- PATCH /api/books/ - Partially update book 
   - example of input:
     ````json
     {
       "availableCopies": 2
     }
     ````
   - example of output:
     ````json
     {
       "id": 3,
       "title": "One Hundred Years of Solitude",
       "authorName": "Gabriel García Márquez",
       "authorId": 1,
       "gender": "Magical realism",
       "availableCopies": 1,
       "totalCopies": 100,
       "available": true
     }
     ````
---
## ✍️ Authors Management
- GET /api/authors – Get all authors
  - example of output:
    ````json
    [
      {
        "id": 1,
        "name": "Gabriel García Márquez",
        "nationality": "Colombian",
        "biography": "Famous Colombian writer and Nobel Prize winner"
      },
      {
        "id": 2,
        "name": "J.K. Rowling",
        "nationality": "British",
        "biography": "Author of the Harry Potter series, one of the most widely read and successful writers in the world"
      },
      {
        "id": 3,
        "name": "Isaac Asimov",
        "nationality": "United States",
        "biography": "Professor of biochemistry and author of seminal science fiction works such as the Foundation series"
      }
     ]
      ````
- POST /api/authors – Create a new author
  - example of input:
    ````json
      {
       "name": "Jane Austen",
       "nationality": "British",
        "biography": "English novelist whose works reflect the life of the rural bourgeoisie of her time, known for their irony."
      }
    ````
    - example of output:
     ````json
        {
    "id": 6,
    "name": "Jane Austen",
    "nationality": "British",
    "biography": "English novelist whose works reflect the life of the rural bourgeoisie of her time, known for their irony."
        }
    ````
- GET /api/authors/{id} – Get author by ID
    - example of output with id 1:
        ````json
        {
        "id": 1,
        "name": "Gabriel García Márquez",
        "nationality": "Colombian",
        "biography": "Famous Colombian writer and Nobel Prize winner"
        }
        ````
- PUT /api/authors/{id} – Update author by ID 
    - Example of input with id 1:
       ````json
        {
         "id": 1,
         "name": "Gabriel García Márquez",
         "nationality": "Colombian",
         "biography": "Famous Colombian writer and Nobel Prize winner"
        }
       ````
- DELETE /api/authors/{id} – Delete author by ID
   - example of output with id 1:
      ````json
        true
      ````
--- 
## 👤 Users Management
- GET /api/users – Get all users
  - example of output:
      ````json
    [
    {
        "id": 1,
        "username": "john_doe",
          "roles": [
        "ROLE_USER"
      ],
      "penalityDate": "2025-11-17T23:33:23.989786",
      "penalized": true
    },
    {
        "id": 3,
        "username": "Agustin",
        "roles": [
        "ROLE_ADMIN",
        "ROLE_USER"
      ],
     "penalityDate": null,
     "penalized": false
    }
    ]
      ````
- GET /api/users/isPenalized - Get all penalized users
  - example of output:
      ````json
    [
      {
        "id": 1,
        "username": "john_doe",
        "roles": [
          "ROLE_USER"
        ],
        "penalityDate": "2025-11-17T23:33:23.989786",
        "penalized": true
      },
      {
        "id": 3,
        "username": "Agustin",
        "roles": [
        "ROLE_ADMIN",
        "ROLE_USER"
      ],
     "penalityDate": "2025-12-17T23:33:23.124186",
     "penalized": true
      }
      
    ]
      ````
- GET /api/users/isNotPenalized - Get all non-penalized users
  - example of output:
    ````json
    [
      {
        "id": 4,
        "username": "Leo",
        "roles": [
          "ROLE_USER"
         ],
        "penalityDate": null,
        "penalized": false
      }
    ]
    ````
- POST /api/users – Create a new user
  - example of input:
    ````json
    {
      "username": "Leo",
      "password": "ElBarca12."
    }
    ````
   - example of output:
    ````json
    {
      "id": 4,
      "username": "Leo",
      "roles": [
        "ROLE_USER"
       ],
      "penalityDate": null,
      "penalized": false
    } 
    ````

- GET /api/users/{id} – Get user by ID
  - example of output with id 4:
    ````json
    {
      "id": 4,
      "username": "Leo",
      "roles": [
        "ROLE_USER"
       ],
      "penalityDate": null,
      "penalized": false
    } 
    ````

- DELETE /api/users/{id} – Delete user by ID
   - example of output with id 4:
      ````json
      true
      ````
   

- PATCH /api/users/{id} – Partially update user
  - example of input:
    ````json
    {
      "username": "Leonel."
    }
    ````
  - example of output:
    ````json
    {
      "id": 4,
      "username": "Leonel.",
      "roles": [
        "ROLE_USER"
       ],
      "penalityDate": null,
      "penalized": false
    } 
    ````

- PATCH /api/users/penalize/{id} – Penalize user
  - example of output with id 4:
     ````json
      true
      ````
---
## 📄 Loans Management 
- POST /api/loans – Create a loan
  - example of input:
    ````json
    {
      "bookId": 5, 
      "idUser": 3,
      "stock": 2
    }
    ````
  - example of output:
    ````json
    {
      "id": 7,
      "stock": 2,
        "book": {
          "id": 5,
          "title": "Harry Potter and the Philosopher's Stone - Special Edition"
    },
      "user": {
         "id": 3,
         "name": "Agustin"
    },
      "loanDate": "2025-12-30T00:40:39.252405119",
      "returnDate": "2026-01-09T00:40:39.25367267",
      "returned": false
    }
    ````
- POST /api/loans/multipleLoan – Create multiple loans
   - example of input :
      ````json
      {
        "idUser": 3,
        "bookIds": [
          {
          "bookId": 3,
          "stock": 2
          },
          {
          "bookId": 5,
          "stock": 1
          }
        ]
      }
      ````
   - example of output:
      ````json
      [
        {
          "id": 8,
          "stock": 2,
          "book": {
            "id": 3,
            "title": "One Hundred Years of Solitude"
            },
          "user": {
            "id": 3,
            "name": "Agustin"
            },
         "loanDate": "2025-12-30T00:56:25.33178967",
         "returnDate": "2026-01-09T00:56:25.332465029",
         "returned": false
       },
       {
          "id": 9,
          "stock": 1,
          "book": {
            "id": 5,
            "title": "Harry Potter and the Philosopher's Stone - Special Edition"
            },
          "user": {
            "id": 3,
            "name": "Agustin"
            },
         "loanDate": "2025-12-30T00:56:25.337579877",
         "returnDate": "2026-01-09T00:56:25.338012609",
         "returned": false
       }
     ]
      ````
- PATCH /api/loans/returnLoan/{id} – Return loan
  - example of output with id 7:
    ````json
    {
    "id": 7,
    "stock": 2,
    "book": {
        "id": 5,
        "title": "Harry Potter and the Philosopher's Stone - Special Edition"
    },
    "user": {
        "id": 3,
        "name": "Agustin"
    },
    "loanDate": "2025-12-30T00:40:39.252405",
    "returnDate": "2026-01-09T00:40:39.253673",
    "returned": true
    }
    ````
    
- GET /api/loans/getLoansByUserId/{id} – Get loans by user ID
  - example of output with id 3:
    ````json
    [
      {
        "id": 3,
        "stock": 2,
        "book": {
            "id": 3,
            "title": "One Hundred Years of Solitude"
          },
        "user": {
            "id": 3,
            "name": "Agustin"
          },
        "loanDate": "2025-10-18T23:36:46.522032",
        "returnDate": "2025-10-28T23:36:46.525558",
        "returned": false
      },
      {
        "id": 4,
        "stock": 47,
        "book": {
            "id": 3,
            "title": "One Hundred Years of Solitude"
          },
        "user": {
            "id": 3,
            "name": "Agustin"
         },
        "loanDate": "2025-10-18T23:37:17.508153",
        "returnDate": "2025-10-28T23:37:17.510854",
        "returned": true
      },
      {
        "id": 7,
        "stock": 2,
        "book": {
            "id": 5,
            "title": "Harry Potter and the Philosopher's Stone - Special Edition"
         },
        "user": {
            "id": 3,
            "name": "Agustin"
        },
        "loanDate": "2025-12-30T00:40:39.252405",
        "returnDate": "2026-01-09T00:40:39.253673",
        "returned": true
      },
      {
        "id": 8,
        "stock": 2,
        "book": {
            "id": 3,
            "title": "One Hundred Years of Solitude"
        },
        "user": {
            "id": 3,
            "name": "Agustin"
        },
        "loanDate": "2025-12-30T00:56:25.33179",
        "returnDate": "2026-01-09T00:56:25.332465",
        "returned": false
      },
      {
        "id": 9,
        "stock": 1,
        "book": {
            "id": 5,
            "title": "Harry Potter and the Philosopher's Stone - Special Edition"
        },
        "user": {
            "id": 3,
            "name": "Agustin"
        },
        "loanDate": "2025-12-30T00:56:25.33758",
        "returnDate": "2026-01-09T00:56:25.338013",
        "returned": false
      }
     ]
    ````
- Patch /api/loans/returnMultipleLoans - Return multiple loans
  - example of input:
    ````json
    {
      "loanIds": [8,9]
    }
    ````
  - example of output:
    ````json
    [
      {
        "id": 8,
        "stock": 2,
        "book": {
          "id": 3,
          "title": "One Hundred Years of Solitude"
        },
        "user": {
          "id": 3,
          "name": "Agustin"
        },
        "loanDate": "2025-12-30T00:56:25.33178967",
        "returnDate": "2026-01-09T00:56:25.332465029",
        "returned": true
      },
      {
        "id": 9,
        "stock": 1,
        "book": {
          "id": 5,
          "title": "Harry Potter and the Philosopher's Stone - Special Edition"
        },
        "user": {
          "id": 3,
          "name": "Agustin"
        },
        "loanDate": "2025-12-30T00:56:25.337579877",
        "returnDate": "2026-01-09T00:56:25.338012609",
        "returned": true
      }
    ]
    ````
---
# 📂 Documentation
- Javadoc (API): docs//apidocs/index.html 
- Direct link: [Open Javadoc](./docs/apidocs/index.html) 
- Javadoc can also be generated with Maven: 
- ./mvnw javadoc:javadoc (output: target/site/apidocs) 
- Additional documentation may be placed under docs/.


target/site/apidocs
# 🧪 Running in Production
``bash
./mvnw clean package -DskipTests
java -jar target/*.jar
``
Use:

- Environment variables

- External .properties files

- Secure secrets management

# 📝 Notes
Lombok is optional; enable annotation processing in your IDE if used.

Review pom.xml for plugins and build configuration.

```md
## 🚧 Future Improvements
- Pagination & sorting
- Swagger / OpenAPI
- Refresh tokens
- Docker support
- Unit & integration tests