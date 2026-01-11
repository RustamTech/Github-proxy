# GitHub Repository Proxy

REST API proxy for listing GitHub user repositories (non-forks only).

## Requirements
- Java 25
- Spring Boot 4.0
- Gradle

## Build and Run

### Running the application
```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

### Building
```bash
./gradlew build
```

## API Endpoints

### GET /users/{username}/repositories

Returns all repositories for a GitHub user that are NOT forks.

**Example request:**
```bash
curl http://localhost:8080/users/octocat/repositories
```

**Successful response (200 OK):**
```json
[
  {
    "repositoryName": "Hello-World",
    "ownerLogin": "octocat",
    "branches": [
      {
        "name": "master",
        "lastCommitSha": "7fd1a60b01f91b314f59955a4e4d4e80d8edf11d"
      },
      {
        "name": "test",
        "lastCommitSha": "b3cbd5bbd7e81436d2eee04537ea2b4c0cad4cdf"
      }
    ]
  }
]
```

**Error response (404 NOT FOUND):**
```json
{
  "status": 404,
  "message": "GitHub user 'nonexistent' not found."
}
```

## Testing

### Running tests
```bash
./gradlew test
```

### Test coverage
The project includes integration tests using WireMock to emulate the GitHub API:
- Returns only non-fork repositories with branches
- Handles non-existent users (404 error)
- Handles users with only forks (empty list)
- Handles multiple repositories with multiple branches

## Technology Stack
- Java 25
- Spring Boot 4.0.1
- Spring Web
- WireMock 3.3.1 (for testing)
- JUnit 5
- AssertJ

## Architecture
```
Controller (RepoController) 
    ↓
Service (RepoService)
    ↓
Client (GitHubClient) → GitHub API
```

## Configuration

By default, the application uses `https://api.github.com`.
You can override this in `application.properties`:
```properties
github.api.url=https://api.github.com
```

## Project Structure
```
src/
├── main/
│   └── java/
│       └── com/atipera/github_proxy/
│           ├── config/
│           │   └── RestTemplateConfig.java
│           ├── controller/
│           │   └── RepoController.java
│           ├── dto/
│           │   ├── BranchDetails.java
│           │   ├── ErrorResponse.java
│           │   └── RepoDetails.java
│           ├── exception/
│           │   ├── GlobalHandlerException.java
│           │   └── UserNotFoundException.java
│           ├── model/
│           │   ├── GitHubBranch.java
│           │   ├── GitHubCommit.java
│           │   ├── GitHubOwner.java
│           │   └── GitHubRepo.java
│           ├── service/
│           │   ├── GitHubClient.java
│           │   └── RepoService.java
│           └── GithubProxyApplication.java
└── test/
    └── java/
        └── com/atipera/github_proxy/
            └── RepoIntegrationTest.java
```

## API Documentation

### Endpoint Details

#### GET /users/{username}/repositories

**Path Parameters:**
- `username` (required) - GitHub username

**Response Fields:**
- `repositoryName` - Name of the repository
- `ownerLogin` - Repository owner's login
- `branches` - Array of branches
    - `name` - Branch name
    - `lastCommitSha` - SHA of the last commit on the branch

**HTTP Status Codes:**
- `200 OK` - Successfully retrieved repositories
- `404 NOT FOUND` - User does not exist on GitHub

**Notes:**
- Only non-fork repositories are returned
- Empty array is returned if user has only forks
- Accepts `application/json` content type