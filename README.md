# SET B — ESE Question Paper SSED (AI316B)

## Task: Deployment of Fullstack Applications in Kubernetes

| Particular | Details |
|---|---|
| Task | Deployment and Monitoring of an Online Food Ordering System |
| Duration | 3 Hours |
| Maximum Marks | 100 |
| Questions | 2 (50 marks each) |

## General Instructions

1. Attempt both questions. Both questions are based on the **same Online Food Ordering application** supplied in the Set B starter project.
2. Use Minikube, Kind, or any available Kubernetes cluster.
3. Build and push application images to Docker Hub or another accessible container registry.
4. Use standard Kubernetes resources and YAML manifests. Do not use cloud-provider-specific services.
5. Use Ingress where available; otherwise use NodePort or `kubectl port-forward`.
6. Use the supplied Angular frontend, Java Spring Boot backend, and MySQL database as the application baseline.
7. You may modify the supplied source code and configuration to complete the tasks.
8. Submit source code, Dockerfiles, Kubernetes manifests, Prometheus configuration, Grafana dashboard export, screenshots, and a README containing commands and URLs.
9. **Fork the Repository:** Before cloning the starter project, students must fork the official Set A repository into their own GitHub account.

10. **Clone Your Fork:** Clone the forked repository to your local system. Do not directly clone the instructor's original repository.

11. **Work on Your Fork:** Complete all tasks, including Dockerfiles, Kubernetes manifests, Prometheus configuration, Grafana dashboard exports, and documentation, within your forked repository.

12. **Commit and Push:** Commit your changes regularly with meaningful commit messages and push them to your forked GitHub repository.

13. **Create a Pull Request:** Once all tasks are completed, create a Pull Request (PR) from your forked repository to the original instructor repository.

14. **PR Documentation:** Include your name, university roll number, deployment details, application URL, and a summary of completed tasks in the Pull Request description.

15. **Final Submission:** Submit the following on Moodle:
    - GitHub repository URL (forked repository).
    - Pull Request URL.
    - Completed project source code and configuration files.
    - Screenshots and evidence of successful deployment and monitoring.
    - README.md containing setup instructions, application URLs, and verification steps.

**Important:** Submission through a GitHub Pull Request is mandatory. Submissions without a valid Pull Request will be considered incomplete.

---

# Q1. Containerization and Kubernetes Deployment of the Online Food Ordering System (50 Marks)

## Scenario

A food delivery company wants to deploy an Online Food Ordering System. Customers can browse a sample menu, select food items, and place demo orders.

The supplied starter application contains:

- **Frontend:** Angular application.
- **Backend:** Java Spring Boot REST API.
- **Database:** MySQL configuration and service.
- **API endpoints:** `/api/menu`, `/api/orders`, `/health`, and `/actuator/prometheus`.

Your task is to containerize the application and deploy it on Kubernetes.

### Part A — Docker Containerization (10 Marks)

1. Review the supplied Angular and Spring Boot source code.
2. Create or optimize Dockerfiles for the Angular frontend and Spring Boot backend.
3. Use multi-stage builds to separate build-time and runtime environments.
4. Build and tag both images.
5. Push both images to Docker Hub or another accessible registry.
6. Configure the backend's MySQL connection using environment variables.

### Part B — Kubernetes Deployment (30 Marks)

Create and apply Kubernetes manifests to deploy the application.

1. Create a Namespace named `food-ordering`.
2. Create Deployments for frontend, backend, and MySQL.
3. Create ClusterIP Services for backend and MySQL.
4. Expose the frontend using Ingress or NodePort.
5. Create a ConfigMap for non-sensitive configuration such as database host, database name, and application port.
6. Create a Secret for MySQL credentials.
7. Create a PVC for MySQL data persistence.
8. Configure CPU and memory requests and limits for frontend and backend.
9. Configure liveness and readiness probes for the Spring Boot backend using `/health`.
10. Configure the backend to use Kubernetes Service DNS to connect to MySQL.
11. Verify that the frontend can retrieve the menu and submit a demo order through the backend.

### Verification

- `kubectl get pods -n food-ordering` shows the application Pods Running/Ready.
- `kubectl get svc -n food-ordering` shows the expected Services.
- `kubectl get pvc -n food-ordering` shows the database PVC Bound, where dynamic provisioning is available.
- The frontend is accessible through the configured URL or port-forward.
- The menu loads and a demo order request returns a successful response.

### Q1 Deliverables

- Angular and Spring Boot Dockerfiles.
- Docker image names and registry links.
- Namespace, Deployment, Service, ConfigMap, Secret, PVC, and Ingress/NodePort manifests.
- Screenshots or command output showing successful deployment.
- Application URL and test evidence for menu retrieval and demo order submission.

**Expected Outcome:** The Online Food Ordering frontend, backend, and MySQL database are containerized and deployed on Kubernetes, with working service connectivity, configuration, health probes, and persistent database storage.

### Q1 Marking Scheme

| Component | Marks |
|---|---:|
| Frontend and backend Dockerfiles/builds | 6 |
| Image tagging and registry push | 4 |
| Namespace, Deployments and Services | 10 |
| ConfigMap and Secret | 4 |
| MySQL PVC and persistence configuration | 4 |
| Ingress/NodePort and application connectivity | 4 |
| Resource requests/limits and health probes | 4 |
| Demonstration and deployment evidence | 4 |
| Documentation and submission quality | 4 |
| **Total** | **50** |

---

# Q2. Performance Monitoring, Dashboarding and Alerting for the Online Food Ordering System (50 Marks)

## Scenario

The Online Food Ordering System has been deployed successfully. The company wants to monitor API traffic, response latency, and server errors to ensure a responsive customer experience.

Continue working with the **same Online Food Ordering deployment from Q1**. Do not create a different application.

### Part A — Application Metrics and Prometheus (20 Marks)

1. Verify that the Spring Boot application exposes Prometheus-compatible metrics at `/actuator/prometheus`.
2. Ensure Spring Boot Actuator and the Micrometer Prometheus registry are enabled.
3. Configure Prometheus to scrape the backend Service in the `food-ordering` Namespace.
4. Verify that the backend scrape target is `UP`.
5. Execute and explain these PromQL queries. The metric names below are standard Micrometer HTTP server metric names; adapt them only if the deployed instrumentation differs.

**Query 1 — HTTP request rate**
```promql
sum(rate(http_server_requests_seconds_count[5m]))
```

**Query 2 — 95th percentile HTTP response latency**
```promql
histogram_quantile(
  0.95,
  sum by (le) (
    rate(http_server_requests_seconds_bucket[5m])
  )
)
```

**Query 3 — HTTP 5xx response rate**
```promql
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
```

### Part B — Grafana Dashboard (15 Marks)

Connect Grafana to Prometheus and create a dashboard named **Food Ordering Application Performance**.

Include the following panels:

1. HTTP request rate over time.
2. 95th percentile HTTP response latency.
3. HTTP 5xx response rate.
4. Backend Pod availability or readiness, if kube-state-metrics is available.

For each panel, provide a meaningful title, correct query, and suitable visualization.

### Part C — Alerting (10 Marks)

Create one Grafana alert rule:

- Alert condition: 95th percentile HTTP response latency exceeds 1 second for 2 consecutive minutes.
- Use a minimum-traffic condition or explain how you avoid false alerts when there are no requests.
- Configure an alert evaluation interval and a meaningful rule name.
- Demonstrate the alert rule using a controlled test condition or simulated metric if necessary. External email delivery is not required.

### Part D — Verification and Documentation (5 Marks)

1. Demonstrate the Prometheus target status.
2. Demonstrate all dashboard panels with collected data.
3. Show the configured alert rule and its evaluation status.
4. Submit the Prometheus configuration, Grafana dashboard JSON export, screenshots, and PromQL queries.

### Q2 Deliverables

- Spring Boot metrics endpoint evidence.
- Prometheus scrape configuration.
- Three PromQL queries and their output screenshots.
- Grafana dashboard JSON export.
- Dashboard screenshots showing the required panels.
- Alert rule configuration and screenshot.
- Short README explaining how to reproduce the monitoring setup.

**Expected Outcome:** The deployed Online Food Ordering application is monitored through Prometheus, visualized in Grafana, and protected by a latency alert rule.

### Q2 Marking Scheme

| Component | Marks |
|---|---:|
| Spring Boot Actuator and Prometheus metrics | 6 |
| Prometheus scrape configuration and target verification | 6 |
| Three PromQL queries and interpretation | 8 |
| Grafana data source and dashboard panels | 15 |
| Alert rule configuration and demonstration | 10 |
| Documentation and evidence | 5 |
| **Total** | **50** |

---

## Examiner Notes

1. Students may use `kube-prometheus-stack` or manually deployed Prometheus and Grafana.
2. Prometheus must be able to reach the Spring Boot metrics endpoint through a Kubernetes Service or another documented in-cluster target.
3. Micrometer metric names and labels may vary with application versions and configuration. Accept equivalent working PromQL queries when students document the metrics exposed by their application.
4. Pod readiness metrics may require kube-state-metrics. If it is not available in the examination cluster, assess the application metrics panels and allow students to document the missing cluster-level exporter.
5. HPA is not required in this Set B paper.
6. Use the cluster's default StorageClass for PVC provisioning where available. If dynamic provisioning is unavailable, assess the PVC manifest and documented storage limitation fairly.
7. Award marks for working, verifiable configurations rather than the mere presence of YAML files.

---

# Submission & Implementation Documentation

- **Student Name:** `[YOUR NAME]`
- **University Roll Number:** `[YOUR UNIVERSITY ROLL NUMBER]`
- **Forked GitHub Repository:** `https://github.com/Ishatyagi06/SSED-ESE-Set-B`
- **Cluster Environment:** Docker Desktop Kubernetes (`kind` v1.36.1, single control-plane node `desktop-control-plane`)
- **Container Registry Images:**
  - Backend: `ishatyagi06/food-ordering-backend:1.0.0` (`https://hub.docker.com/r/ishatyagi06/food-ordering-backend`)
  - Frontend: `ishatyagi06/food-ordering-frontend:1.0.0` (`https://hub.docker.com/r/ishatyagi06/food-ordering-frontend`)

---

## Project Structure

```text
├── backend/
│   ├── Dockerfile                     # Multi-stage Maven + Eclipse Temurin 17 JRE Alpine build
│   ├── .dockerignore
│   ├── pom.xml
│   └── src/main/...
├── frontend/
│   ├── Dockerfile                     # Multi-stage Node 20 Alpine + Nginx 1.27 Alpine build
│   ├── .dockerignore
│   ├── nginx.conf                     # Reverse proxies /api/ and /actuator/ to http://backend:8080
│   └── src/...
├── k8s/
│   ├── 00-namespace.yaml              # food-ordering Namespace
│   ├── 01-configmap.yaml              # DB host/port/name, Spring datasource URL, server port
│   ├── 02-secret.yaml                 # MySQL and Spring datasource credentials
│   ├── 03-database-pvc.yaml           # 1Gi PersistentVolumeClaim (standard StorageClass)
│   ├── 04-database.yaml               # MySQL 8.0 Deployment (with startup/readiness/liveness probes) + ClusterIP Service
│   ├── 05-backend.yaml                # Spring Boot Deployment (resource limits, /health probes) + ClusterIP Service
│   ├── 06-frontend.yaml               # Angular/Nginx Deployment (resource limits) + NodePort Service (30080)
│   └── 07-ingress.yaml                # Standard Ingress manifest (food-ordering.local)
├── prometheus/
│   └── prometheus.yml                 # Scrape config for backend (/actuator/prometheus) & kube-state-metrics
├── monitoring/
│   ├── README.md                      # Monitoring setup reproduction guide
│   ├── 00-namespace.yaml              # monitoring Namespace
│   ├── 01-kube-state-metrics.yaml     # kube-state-metrics Deployment, RBAC & Service
│   ├── 02-prometheus.yaml             # Prometheus Deployment, RBAC, ConfigMap & Service
│   └── 03-grafana.yaml                # Grafana Deployment, Datasource & Dashboard provisioning
├── grafana/
│   ├── food-ordering-dashboard.json   # Exported "Food Ordering Application Performance" dashboard
│   └── alert-rule.json                # Exported "High Backend P95 Latency (>1s)" alert rule
├── screenshots/                       # Evidence screenshots (SS-01 to SS-12)
└── docker-compose.yml                 # Optional local multi-container setup
```

---

## Q1 Setup & Verification Commands

### 1. Build and Push Docker Images
```powershell
docker build -t ishatyagi06/food-ordering-backend:1.0.0 -t ishatyagi06/food-ordering-backend:latest ./backend
docker build -t ishatyagi06/food-ordering-frontend:1.0.0 -t ishatyagi06/food-ordering-frontend:latest ./frontend

docker login
docker push ishatyagi06/food-ordering-backend:1.0.0
docker push ishatyagi06/food-ordering-backend:latest
docker push ishatyagi06/food-ordering-frontend:1.0.0
docker push ishatyagi06/food-ordering-frontend:latest
```

### 2. Deploy Kubernetes Manifests
```powershell
kubectl apply -f k8s/
kubectl rollout status deployment/mysql -n food-ordering
kubectl rollout status deployment/backend -n food-ordering
kubectl rollout status deployment/frontend -n food-ordering
```

### 3. Verify Q1 Deployment & Connectivity
```powershell
kubectl get all,pvc,cm,secret,ingress -n food-ordering

# Port-forward Frontend (8081 -> 80) and Backend (8080 -> 8080)
kubectl port-forward svc/frontend 8081:80 -n food-ordering
kubectl port-forward svc/backend 8080:8080 -n food-ordering
```

### 4. Application URLs & API Verification
- **Frontend Web UI:** `http://localhost:8081` (or NodePort `30080` / Ingress host `food-ordering.local` when Ingress controller is installed)
- **Backend Health Check:** `http://localhost:8080/health` → `{"status":"ok"}`
- **Backend Prometheus Metrics:** `http://localhost:8080/actuator/prometheus`
- **Menu API (`GET /api/menu`):** Returns `Margherita Pizza`, `Veg Burger`, `Pasta Alfredo`
- **Demo Order API (`POST /api/orders`):**
  ```powershell
  Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/orders" `
    -ContentType "application/json" `
    -Body '{"items":[{"id":1,"name":"Margherita Pizza","price":249}]}'
  ```
  Returns `{"message":"Demo order received","orderId":"FOOD-...","persistedToDb":true,...}` confirming MySQL connectivity via Kubernetes Service DNS (`mysql:3306`).

---

## Q2 Setup, PromQL Queries & Alerting

### 1. Deploy Monitoring Stack
```powershell
kubectl apply -f monitoring/00-namespace.yaml
kubectl apply -f monitoring/01-kube-state-metrics.yaml
kubectl apply -f monitoring/02-prometheus.yaml

kubectl create configmap grafana-dashboards `
  --from-file=food-ordering-dashboard.json=grafana/food-ordering-dashboard.json `
  -n monitoring --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -f monitoring/03-grafana.yaml

kubectl port-forward svc/prometheus 9090:9090 -n monitoring
kubectl port-forward svc/grafana 3000:3000 -n monitoring
```

### 2. Monitoring URLs
- **Prometheus UI:** `http://localhost:9090` (Targets: `http://localhost:9090/targets`)
- **Grafana UI:** `http://localhost:3000` (Username: `admin`, Password: `admin`)

### 3. PromQL Queries Executed
1. **HTTP Request Rate:**
   ```promql
   sum(rate(http_server_requests_seconds_count[5m]))
   ```
   Calculates total requests per second across all Spring Boot HTTP endpoints over a 5-minute window.
2. **95th Percentile HTTP Response Latency:**
   ```promql
   histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[5m])))
   ```
   Uses Micrometer histogram buckets (`http_server_requests_seconds_bucket`) to compute the 95th percentile response time in seconds.
3. **HTTP 5xx Response Rate:**
   ```promql
   sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
   ```
   Measures per-second rate of `5xx` server errors (returns empty / `0` when the application has no 5xx failures).
4. **Backend Pod Availability (Panel 4 via `kube-state-metrics`):**
   ```promql
   sum(kube_pod_status_ready{namespace="food-ordering", pod=~"backend-.*", condition="true"})
   ```

### 4. Grafana Alert Rule Demonstration
- **Rule Name:** `High Backend P95 Latency (>1s)` (stored in `grafana/alert-rule.json`)
- **Condition:** `histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[1m]))) > 1` AND `sum(rate(http_server_requests_seconds_count[1m])) > 0.05`
- **False-Alert Prevention:** The minimum-traffic guard (`> 0.05 req/s`) suppresses alerts during idle periods or isolated cold-start spikes.
- **Evaluation & Pending Window:** Evaluates every `30s`; requires `2m` consecutive violation before firing.
- **Controlled Latency Trigger Test:**
  ```powershell
  1..90 | ForEach-Object { Invoke-RestMethod "http://localhost:8081/api/menu?delayMs=1500" | Out-Null; Start-Sleep -Milliseconds 300 }
  ```
  Observed transitions: `inactive` → `pending` (at 30s–120s) → `firing` (`Alerting`, at 150s).
