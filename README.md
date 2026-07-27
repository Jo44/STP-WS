# Save the Place — WebService

REST API for Save the Place project, dedicated to managing geographical places and placelists

## Features

- Sign-up and login using an email address and password or Google OAuth 2.0
- Authentication using Refresh Tokens, STPTs, and JWTs
- Creation, retrieval, update, and deletion of places
- Creation, retrieval, update, and deletion of placelists
- Public and private visibility management
- Comment, rating, and photo management
- Association and removal of places in placelists
- Limits tailored to regular users and tourist offices

## Architecture

The project follows a layered architecture inspired by Clean Architecture

- `application` contains ports, business services, mappers, and use cases
- `config` contains configuration loading and Hibernate initialization
- `data` contains Hibernate entities, repositories, and technical adapters
- `domain` contains independent DTOs, exceptions, and domain objects
- `presentation` contains JAX-RS endpoints, filters, validation, and error mappers

ArchUnit tests enforce the dependencies allowed between layers

## Technologies

- Java 21
- Jakarta EE 11
- Jersey 4
- HK2
- Hibernate 7
- HikariCP
- MariaDB
- Jackson
- JJWT
- Log4j 2
- JUnit Jupiter
- Mockito
- ArchUnit
- Maven

## Prerequisites

- JDK 21 or a compatible later version
- Maven 3.9 or later
- MariaDB 10.6 or later
- Tomcat 11 for deployment
- A `SAVETHEPLACE` environment variable pointing to the application's data directory

The directory referenced by `SAVETHEPLACE` must allow the creation of the `logs` and `reports` subdirectories


## Business limits

Regular user

- 50 places
- 5 photos per place
- 5 placelists
- 10 places per placelist

Tourist office

- 500 places
- 20 photos per place
- 20 placelists
- 100 places per placelist

## Authentication

- The Refresh Token can be renewed for one month after its last use
- The STPT is valid for 24 hours and can be used to request a JWT
- The JWT is valid for one hour and protects the API resources
- Logging out revokes the Refresh Token and prevents JWT renewal with an STPT associated with an inactive session
- New passwords must contain at least 12 characters before BCrypt hashing

Signed tokens contain only the user's technical identifier and their time-related metadata

## API

Root path

```text
/api
```

Main resources

- `/api/auth` for session status, sign-up, login, token renewal, and logout
- `/api/bug-report` for multipart bug report submission
- `/api/place` for places, comments, and photos
- `/api/placelist` for placelists, comments, and place associations

All routes outside authentication require the following header

```http
Authorization: Bearer <jwt>
```

## Security

- Hibernate queries use bound parameters
- Passwords are hashed with BCrypt
- Report files are limited to 10 MiB and protected against path traversal
- Technical error responses do not disclose internal details
- JDBC connections are managed by HikariCP
- HTTPS and rate limiting must be enforced by Nginx

## Quality

- 605 automated tests
- Coverage measured at more than 85% of lines and 67% of branches during the release audit
- Javadoc validation with no errors or warnings
- Automated architecture checks with ArchUnit

## Changelog

Update 1.0.0 - 2026-07-27 :
- Initial commit  
