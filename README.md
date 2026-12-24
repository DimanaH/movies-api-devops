# Movies API

[![CI](https://github.com/DimanaH/movies-api-devops/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/DimanaH/movies-api-devops/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=DimanaH_movies-api-devops&metric=alert_status)](https://sonarcloud.io/project/overview?id=DimanaH_movies-api-devops)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=DimanaH_movies-api-devops&metric=coverage)](https://sonarcloud.io/project/overview?id=DimanaH_movies-api-devops)

A small REST API for a movie watchlist, with an automated pipeline around it. The application is simple on purpose. The focus is on how a change gets from a commit to a running application safely.

## How a change is delivered

```mermaid
flowchart LR
    A[Issue] --> B[Feature branch] --> C[Pull request]
    C --> D[Build and test]
    D --> E[Sonar analysis]
    E --> F[Docker image]
    F --> G[Trivy scan]
    G --> H[Deploy to Kubernetes]
    H --> I[Smoke test]
    I --> J[Merge to master]
    D & E & G & I -. failure .-> K[Fix and push again]
    K -.-> C
```

Each step starts only if the previous one has passed. The same pipeline runs again after the merge to `master`.

| Job | What it does | What stops it |
|---|---|---|
| **Build and test** | Compiles the code, runs the tests, sends the code and coverage to SonarQube Cloud | A failing test or a failed quality gate |
| **Docker image** | Builds the image and scans it with Trivy | A HIGH or CRITICAL vulnerability that has a fix |
| **Deploy to Kubernetes** | Deploys to a temporary `kind` cluster and calls the API | A failed rollout, a failing request or a wrong version |

The pipeline is defined in [`.github/workflows/ci.yml`](.github/workflows/ci.yml).

## API

| Method | Path | Description | Responses |
|---|---|---|---|
| GET | `/api/movies` | All movies | 200 |
| GET | `/api/movies/unwatched` | Movies not watched yet | 200 |
| GET | `/api/movies/{id}` | One movie | 200, 404 |
| POST | `/api/movies` | Add a movie | 201, 400 |
| PUT | `/api/movies/{id}/watched` | Mark a movie as watched | 200, 404 |
| DELETE | `/api/movies/{id}` | Delete a movie | 204, 404 |
| GET | `/api/version` | Running version | 200 |
| GET | `/actuator/health` | Health status | 200 |

Movies are kept in memory, so they are reset when the application restarts.

## Running the project

### With Java 25

```bash
./mvnw spring-boot:run
```

On Windows use `.\mvnw.cmd spring-boot:run`. Swagger UI is at <http://localhost:8080/swagger-ui.html>.

### With Docker

```bash
docker build -t movies-api .
docker run --rm -p 8080:8080 movies-api
```

### With Kubernetes (minikube)

```bash
minikube start
docker build -t movies-api .
minikube image load movies-api:latest
kubectl apply -f k8s/
kubectl rollout status deployment/movies-api
kubectl port-forward service/movies-api 8080:80
```

Then open <http://localhost:8080/api/movies>.

## Tests

```bash
./mvnw verify
```

- **Service tests** check the logic directly.
- **Controller tests** use MockMvc to check paths, JSON and status codes without starting a server.
- **Context test** checks that the application starts.

JaCoCo measures the coverage and Sonar shows it.

## Branching

The project uses GitHub Flow. Every task has an issue and a short-lived branch, and gets into `master` through a pull request. A ruleset on `master` requires a pull request with passing checks.

## Security

- **SAST:** Sonar checks the source code of the application.
- **Image scanning:** Trivy checks the operating system packages and the libraries in the image.
- **Secrets:** the Sonar token is stored in GitHub Secrets.
- **Least privilege:** the pipeline can only read the repository, and the container does not run as root.
- **Small image:** a multi-stage build leaves the source code and build tools out of the final image.

### Deep dive: command injection

Two pull requests show how SAST stops a vulnerability. They are left open on purpose and are never merged.

| Pull request | Code | Result |
|---|---|---|
| [#8](https://github.com/DimanaH/movies-api-devops/pull/8) | Puts a request parameter into a shell command | Blocked by Sonar, no image is built and nothing is deployed |
| [#9](https://github.com/DimanaH/movies-api-devops/pull/9) | Accepts only known hosts and runs no system command | All checks pass |

The tests pass in both cases. Tests show that the code works, while SAST follows the user input to the dangerous call and shows that the code is unsafe.

## Kubernetes

- [`k8s/deployment.yaml`](k8s/deployment.yaml) describes the application, its health probes and the rolling update. The old pod stops only after the new one is ready.
- [`k8s/service.yaml`](k8s/service.yaml) gives the application a stable address inside the cluster.

The deployed version is the commit SHA and is visible at `/api/version`.

## Future improvements

- PostgreSQL with Flyway migrations, so that data survives a restart
- Publishing the image to a container registry
- Deployment to a permanent cluster in the cloud, described with Terraform
- Monitoring with Prometheus and Grafana