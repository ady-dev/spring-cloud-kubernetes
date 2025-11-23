# Discovery Service - Spring Cloud Kubernetes

Service Discovery dan Configuration Management menggunakan Spring Cloud Kubernetes.

## 📋 Features

### Core Features
- ✅ **Service Discovery** - Automatic service discovery via Kubernetes API
- ✅ **Configuration Management** - ConfigMap and Secrets integration
- ✅ **Health Monitoring** - Comprehensive health checks
- ✅ **Load Balancing** - Client-side load balancing
- ✅ **Metrics & Monitoring** - Prometheus metrics export
- ✅ **Auto-scaling** - Horizontal Pod Autoscaler support

### Advanced Features
- 🔄 **Auto Refresh** - Automatic configuration reload
- 📊 **Statistics** - Service discovery statistics
- 🔍 **Event Tracking** - Service registration events
- 🛡️ **Circuit Breaker** - Resilience4j integration
- 📈 **Custom Metrics** - Discovery operation metrics

## 🏗️ Architecture
```
┌─────────────────────────────────────────────────────┐
│              Discovery Service                       │
│  ┌──────────────────────────────────────────────┐  │
│  │         Spring Cloud Kubernetes               │  │
│  │  ┌────────────┐  ┌──────────────┐           │  │
│  │  │  Discovery │  │Configuration │           │  │
│  │  │   Client   │  │   Manager    │           │  │
│  │  └────────────┘  └──────────────┘           │  │
│  └──────────────────────────────────────────────┘  │
│                       ▲                              │
│                       │                              │
└───────────────────────┼──────────────────────────────┘
                        │
        ┌───────────────┼───────────────┐
        │               │               │
        ▼               ▼               ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ User Service │ │Order Service │ │Other Services│
└──────────────┘ └──────────────┘ └──────────────┘
```

## 🚀 Getting Started

### Prerequisites

- Java 21
- Maven 3.9+
- Docker 20.10+
- Kubernetes 1.28+
- kubectl configured

### Local Development

1. **Clone Repository**
```bash
git clone 
cd discovery-service
```

2. **Build Application**
```bash
./mvnw clean package
```

3. **Run Locally**
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

4. **Access Endpoints**
- Health: http://localhost:8080/actuator/health
- Discovery API: http://localhost:8080/api/discovery/services
- Metrics: http://localhost:8080/actuator/prometheus
- Swagger: http://localhost:8080/swagger-ui.html

### Docker Development

1. **Build Docker Image**
```bash
make docker-build
# or
docker build -t adycode/discovery-service:1.0.0 .
```

2. **Run with Docker Compose**
```bash
make docker-compose-up
# or
docker-compose up -d
```

3. **View Logs**
```bash
docker-compose logs -f discovery-service
```

## ☸️ Kubernetes Deployment

### Quick Deploy
```bash
# Using Makefile
make k8s-deploy

# Or manually
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/rbac.yaml
kubectl apply -f k8s/discovery-service/
```

### Detailed Steps

1. **Create Namespace**
```bash
kubectl create namespace adycode-microservices
```

2. **Apply RBAC**
```bash
kubectl apply -f k8s/rbac.yaml
```

3. **Deploy Application**
```bash
kubectl apply -f k8s/discovery-service/configmap.yaml
kubectl apply -f k8s/discovery-service/secrets.yaml
kubectl apply -f k8s/discovery-service/deployment.yaml
kubectl apply -f k8s/discovery-service/service.yaml
kubectl apply -f k8s/discovery-service/hpa.yaml
```

4. **Verify Deployment**
```bash
kubectl get all -n adycode-microservices -l app=discovery-service
```

5. **Check Logs**
```bash
kubectl logs -f -n adycode-microservices -l app=discovery-service
```

## 🔧 Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Active profile | `kubernetes` |
| `KUBERNETES_NAMESPACE` | K8s namespace | `default` |
| `DISCOVERY_ENABLED` | Enable discovery | `true` |
| `DISCOVERY_REFRESH_INTERVAL` | Refresh interval (seconds) | `30` |

### ConfigMap Configuration

Edit `k8s/discovery-service/configmap.yaml`:
```yaml
data:
  application.yml: |
    discovery:
      enabled: true
      refresh-interval: 30
      service-labels:
        discovery: "enabled"
```

### Secrets Configuration

Create secrets:
```bash
# From literal
kubectl create secret generic discovery-service-secrets \
  --from-literal=api-key=your-api-key \
  -n adycode-microservices

# From file
kubectl create secret generic discovery-service-secrets \
  --from-file=./secrets/ \
  -n adycode-microservices
```

## 📊 Monitoring

### Health Check
```bash
# Liveness
curl http://localhost:8080/actuator/health/liveness

# Readiness
curl http://localhost:8080/actuator/health/readiness

# Full health
curl http://localhost:8080/actuator/health
```

### Metrics
```bash
# Prometheus metrics
curl http://localhost:8080/actuator/prometheus

# Application metrics
curl http://localhost:8080/actuator/metrics
```

### Grafana Dashboard

Import `grafana-dashboard.json` ke Grafana untuk monitoring visual.

## 🧪 Testing

### Run Tests
```bash
# All tests
make test

# Unit tests only
./mvnw test

# Integration tests
./mvnw verify -P integration-tests
```

### Test Endpoints
```bash
# Test health
make test-health

# Test discovery
make test-discovery

# Or using curl
curl http://localhost:8080/api/discovery/services | jq .
```

## 📖 API Documentation

### Discovery Endpoints

#### Get All Services
```http
GET /api/discovery/services
```

Response:
```json
{
  "totalServices": 3,
  "services": ["service1", "service2", "service3"]
}
```

#### Get Service Instances
```http
GET /api/discovery/services/{serviceName}
```

Response:
```json
{
  "serviceName": "user-service",
  "instanceCount": 2,
  "instances": [
    {
      "instanceId": "user-service-abc123",
      "host": "10.244.0.5",
      "port": 8080,
      "uri": "http://10.244.0.5:8080",
      "secure": false
    }
  ]
}
```

#### Get Service Details
```http
GET /api/discovery/services/{serviceName}/details
```

#### Get Statistics
```http
GET /api/stats
```

### Kubernetes Info Endpoints

#### Get Namespaces
```http
GET /api/k8s/namespaces
```

#### Get Services in Namespace
```http
GET /api/k8s/namespaces/{namespace}/services
```

#### Get Pods in Namespace
```http
GET /api/k8s/namespaces/{namespace}/pods?labelSelector=app=discovery-service
```

## 🔨 Development

### Project Structure Complete
```
discovery-service/
├── src/
│   ├── main/
│   │   ├── java/com/adycode/discovery/
│   │   │   ├── config/
│   │   │   │   ├── DiscoveryProperties.java
│   │   │   │   └── KubernetesConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── DiscoveryController.java
│   │   │   │   ├── KubernetesInfoController.java
│   │   │   │   └── StatisticsController.java
│   │   │   ├── service/
│   │   │   │   └── DiscoveryService.java
│   │   │   ├── health/
│   │   │   │   ├── DiscoveryHealthIndicator.java
│   │   │   │   ├── KubernetesApiHealthIndicator.java
│   │   │   │   └── ServiceInstanceHealthChecker.java
│   │   │   ├── metrics/
│   │   │   │   └── DiscoveryMetrics.java
│   │   │   ├── event/
│   │   │   │   ├── ServiceDiscoveryEvent.java
│   │   │   │   ├── DiscoveryEventPublisher.java
│   │   │   │   └── DiscoveryEventListener.java
│   │   │   └── DiscoveryServiceApplication.java
│   │   └── resources/
│   │       ├── bootstrap.yml
│   │       ├── application.yml
│   │       └── logback-spring.xml
│   └── test/
│       └── java/com/adycode/discovery/
│           ├── DiscoveryServiceIntegrationTest.java
│           └── service/
│               └── DiscoveryServiceTest.java
├── k8s/
│   ├── namespace.yaml
│   ├── rbac.yaml
│   └── discovery-service/
│       ├── configmap.yaml
│       ├── secrets.yaml
│       ├── deployment.yaml
│       ├── service.yaml
│       ├── hpa.yaml
│       ├── pdb.yaml
│       ├── networkpolicy.yaml
│       └── servicemonitor.yaml
├── scripts/
│   ├── build.sh
│   ├── deploy.sh
│   ├── rollback.sh
│   ├── test-deployment.sh
│   └── quickstart.sh
├── Dockerfile
├── .dockerignore
├── docker-compose.yml
├── Makefile
├── pom.xml
├── README.md
└── grafana-dashboard.json
```

### Code Style

- Follow [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- Use Lombok for boilerplate reduction
- Write comprehensive tests (>80% coverage)
- Document public APIs with Javadoc

### Adding New Features

1. Create feature branch
2. Implement feature with tests
3. Update documentation
4. Create pull request

## 🚨 Troubleshooting

### Common Issues

#### Service Discovery Not Working
```bash
# Check RBAC permissions
kubectl get rolebinding -n adycode-microservices

# Check service account
kubectl get sa -n adycode-microservices

# Check pod logs
kubectl logs -n adycode-microservices -l app=discovery-service
```

#### ConfigMap Changes Not Applied
```bash
# Force restart
kubectl rollout restart deployment/discovery-service -n adycode-microservices

# Or enable auto-reload in bootstrap.yml
spring.cloud.kubernetes.reload.enabled: true
```

#### High Memory Usage
```bash
# Check memory limits
kubectl describe pod -n adycode-microservices -l app=discovery-service

# Adjust JVM options in deployment.yaml
JAVA_OPTS: "-Xms256m -Xmx512m"
```

#### Pod Not Ready
```bash
# Check events
kubectl describe pod -n adycode-microservices -l app=discovery-service

# Check health endpoint
kubectl exec -n adycode-microservices  -- wget -qO- localhost:8080/actuator/health
```

## 📚 Additional Resources

- [Spring Cloud Kubernetes Docs](https://spring.io/projects/spring-cloud-kubernetes)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [Prometheus Metrics](https://prometheus.io/docs/)

## 🤝 Contributing

1. Fork repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

## 📄 License

This project is licensed under the MIT License.

## 👥 Authors

- **AdyCode Team** - *Initial work*

## 🙏 Acknowledgments

- Spring Cloud Team
- Kubernetes Community
- Contributors

