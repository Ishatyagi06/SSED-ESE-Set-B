# Monitoring Setup Guide (Prometheus, kube-state-metrics & Grafana)

This directory contains the Kubernetes manifests to reproduce the Q2 monitoring stack in the `monitoring` namespace.

## Components Deployed
1. **`00-namespace.yaml`** — Creates the `monitoring` namespace.
2. **`01-kube-state-metrics.yaml`** — Deploys `kube-state-metrics` (`registry.k8s.io/kube-state-metrics/kube-state-metrics:v2.13.0`) with read-only ClusterRole permissions to expose Kubernetes object readiness metrics (`kube_pod_status_ready`).
3. **`02-prometheus.yaml`** — Deploys Prometheus (`quay.io/prometheus/prometheus:v2.55.1`) with RBAC and a ConfigMap scraping:
   - `food-ordering-spring` at `backend.food-ordering.svc.cluster.local:8080/actuator/prometheus`
   - `kube-state-metrics` at `kube-state-metrics.monitoring.svc.cluster.local:8080/metrics`
   - `prometheus` at `localhost:9090/metrics`
4. **`03-grafana.yaml`** — Deploys Grafana (`grafana/grafana:11.3.0`) with auto-provisioned Prometheus datasource and the **Food Ordering Application Performance** dashboard (`../grafana/food-ordering-dashboard.json`).

## Reproduction Steps
```bash
# 1. Create Grafana dashboard ConfigMap from exported JSON
kubectl create configmap grafana-dashboards \
  --from-file=food-ordering-dashboard.json=../grafana/food-ordering-dashboard.json \
  -n monitoring --dry-run=client -o yaml | kubectl apply -f -

# 2. Apply monitoring manifests
kubectl apply -f .

# 3. Wait for pods to become Ready
kubectl rollout status deployment/kube-state-metrics -n monitoring
kubectl rollout status deployment/prometheus -n monitoring
kubectl rollout status deployment/grafana -n monitoring

# 4. Port-forward Prometheus and Grafana locally
kubectl port-forward svc/prometheus 9090:9090 -n monitoring
kubectl port-forward svc/grafana 3000:3000 -n monitoring
```

## Access URLs
- **Prometheus UI:** `http://localhost:9090` (Targets: `http://localhost:9090/targets`)
- **Grafana UI:** `http://localhost:3000` (Default credentials: `admin` / `admin`)

## Alert Rule (`../grafana/alert-rule.json`)
- **Name:** `High Backend P95 Latency (>1s)`
- **Condition:** `histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[1m]))) > 1` AND `sum(rate(http_server_requests_seconds_count[1m])) > 0.05`
- **Minimum Traffic Guard:** Requires request rate `> 0.05 req/s` so idle periods or isolated cold-start calls do not cause false alerts.
- **Evaluation Interval / Duration:** Evaluated every `30s`, fires after `2m` consecutive breach.
- **Controlled Latency Test:**
  ```powershell
  1..90 | ForEach-Object { Invoke-RestMethod "http://localhost:8081/api/menu?delayMs=1500" | Out-Null; Start-Sleep -Milliseconds 300 }
  ```
