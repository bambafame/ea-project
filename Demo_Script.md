# ELK Stack Demo Script
## Live Demonstration Guide

---

## Pre-Demo Setup Checklist
- [ ] Docker and Docker Compose installed
- [ ] Java 17+ and Maven installed
- [ ] All project files in place
- [ ] ELK stack containers ready
- [ ] Spring Boot application ready
- [ ] Demo data prepared


---

## Demo Part 1: ELK Stack Setup

### Step 1: Start ELK Services
```bash
# Navigate to project directory
cd /Users/bfame/Desktop/MIU/EA

# Start ELK stack
docker-compose up -d

# Verify services are running
docker ps
```

**Expected Output:**
- elasticsearch container running on port 9200
- logstash container running on port 5000
- kibana container running on port 5601

### Step 2: Verify Connectivity
```bash
# Check Elasticsearch
curl http://localhost:9200

# Check Kibana
curl http://localhost:5601
```

**What to Show:**
- Elasticsearch health status
- Kibana loading page
- All services responding

---

## Demo Part 2: Spring Boot Application

### Step 1: Start Application
```bash
# Navigate to Spring Boot app
cd spring-boot-app

# Start application
mvn spring-boot:run
```

**Expected Output:**
- Application starting up
- H2 database initialized
- JPA entities created
- REST endpoints available

### Step 2: Verify Application
```bash
# Check application health
curl http://localhost:8080/actuator/health

# Check demo status
curl http://localhost:8080/api/demo/status
```

**What to Show:**
- Application running successfully
- ELK integration active
- Demo endpoints available

---

## Demo Part 3: Data Generation & Logging

### Step 1: Generate Demo Products
```bash
# Create sample products
curl -X POST http://localhost:8080/api/products/demo/generate
```

**Expected Output:**
- 10 demo products created
- Business events logged to ELK
- Logs visible in application console

### Step 2: Generate Demo Orders
```bash
# Create sample orders
curl -X POST http://localhost:8080/api/orders/demo/generate
```

**Expected Output:**
- 5 demo orders created
- Order events logged to ELK
- Revenue data generated

### Step 3: Simulate Errors
```bash
# Simulate application error
curl -X POST http://localhost:8080/api/demo/simulate-error

# Simulate performance issue
curl -X POST http://localhost:8080/api/demo/simulate-performance-issue
```

**Expected Output:**
- Error logs generated
- Performance warnings logged
- All events sent to ELK stack

---

## Demo Part 4: Kibana Dashboards

### Step 1: Access Kibana
1. Open browser to `http://localhost:5601`
2. Wait for Kibana to load
3. Navigate to Dashboard section

### Step 2: Import Business Dashboard
1. Go to Management → Saved Objects
2. Import `kibana-dashboards/business-dashboard.json`
3. Navigate to the imported dashboard

**What to Show:**
- Orders over time chart
- Revenue metrics
- Top customers pie chart
- Product category performance

### Step 3: Import Technical Dashboard
1. Import `kibana-dashboards/technical-dashboard.json`
2. Navigate to technical monitoring dashboard

**What to Show:**
- Error timeline
- Error breakdown by type
- Application logs by level
- Performance metrics

---

## Demo Part 5: Real-time Monitoring

### Step 1: Generate Burst Events
```bash
# Generate multiple events quickly
curl -X POST http://localhost:8080/api/demo/generate-burst
```

**What to Show:**
- Real-time data flow
- Dashboard updates
- Live monitoring capabilities

### Step 2: Search & Filter
1. Use Kibana Discover to search logs
2. Filter by event type
3. Filter by time range
4. Show correlation capabilities

**Example Queries:**
```
type:business_event AND event_type:order_created
level:ERROR OR error_type:*
timestamp:[now-1h TO now]
```

---

## Demo Part 6: Advanced Features

### Step 1: Custom Visualizations
1. Create new visualization
2. Show different chart types
3. Demonstrate aggregation capabilities

### Step 2: Alerting Setup
1. Show alerting configuration
2. Demonstrate threshold-based alerts
3. Show notification options

### Step 3: Data Export
1. Export dashboard data
2. Show reporting capabilities
3. Demonstrate integration options

---

## Demo Part 7: Business Value Demonstration

### Step 1: Business Insights
**Show Real-time Business Metrics:**
- Current order volume
- Revenue trends
- Customer behavior patterns
- Product performance

### Step 2: Technical Monitoring
**Show Application Health:**
- Error rates
- Performance metrics
- System availability
- Response times

### Step 3: Operational Benefits
**Demonstrate:**
- Faster issue detection
- Better visibility
- Data-driven decisions
- Operational efficiency

---
