#!/bin/bash

# ELK Stack Demo Startup Script
# This script sets up and starts the complete ELK stack demo environment

echo "🚀 Starting ELK Stack Demo Environment"
echo "======================================"

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi

# Check if Java and Maven are available
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 17+ and try again."
    exit 1
fi

if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven and try again."
    exit 1
fi

echo "✅ Prerequisites check passed"

# Function to check service health
check_service() {
    local service=$1
    local url=$2
    local max_attempts=30
    local attempt=1
    
    echo "⏳ Waiting for $service to be ready..."
    
    while [ $attempt -le $max_attempts ]; do
        if curl -s "$url" > /dev/null 2>&1; then
            echo "✅ $service is ready!"
            return 0
        fi
        
        echo "   Attempt $attempt/$max_attempts - waiting..."
        sleep 2
        attempt=$((attempt + 1))
    done
    
    echo "❌ $service failed to start within expected time"
    return 1
}

# Start ELK stack
echo "🐳 Starting ELK stack containers..."
docker-compose up -d

if [ $? -ne 0 ]; then
    echo "❌ Failed to start ELK stack containers"
    exit 1
fi

echo "✅ ELK stack containers started"

# Wait for services to be ready
echo "⏳ Waiting for services to be ready..."
sleep 10

# Check Elasticsearch
if ! check_service "Elasticsearch" "http://localhost:9200"; then
    echo "❌ Elasticsearch health check failed"
    exit 1
fi

# Check Kibana
if ! check_service "Kibana" "http://localhost:5601"; then
    echo "❌ Kibana health check failed"
    exit 1
fi

# Check Logstash
if ! check_service "Logstash" "http://localhost:9600"; then
    echo "❌ Logstash health check failed"
    exit 1
fi

echo ""
echo "🎉 ELK Stack is ready!"
echo "======================"
echo ""
echo "📊 Access Points:"
echo "   • Kibana Dashboard: http://localhost:5601"
echo "   • Elasticsearch: http://localhost:9200"
echo "   • Logstash: http://localhost:9600"
echo ""
echo "🚀 Next Steps:"
echo "   1. Start Spring Boot application:"
echo "      cd spring-boot-app && mvn spring-boot:run"
echo ""
echo "   2. Generate demo data:"
echo "      curl -X POST http://localhost:8080/api/products/demo/generate"
echo "      curl -X POST http://localhost:8080/api/orders/demo/generate"
echo ""
echo "   3. Simulate events:"
echo "      curl -X POST http://localhost:8080/api/demo/generate-burst"
echo ""
echo "📚 Demo Commands:"
echo "   • Check demo status: curl http://localhost:8080/api/demo/status"
echo "   • Simulate error: curl -X POST http://localhost:8080/api/demo/simulate-error"
echo "   • Simulate performance issue: curl -X POST http://localhost:8080/api/demo/simulate-performance-issue"
echo ""
echo "🛑 To stop ELK stack: docker-compose down"
echo "🔄 To restart: docker-compose restart"
echo ""
echo "🎯 Demo is ready for presentation!"
echo ""

# Optional: Start Spring Boot app automatically
read -p "🤔 Would you like to start the Spring Boot application now? (y/n): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "🚀 Starting Spring Boot application..."
    cd spring-boot-app
    mvn spring-boot:run
else
    echo "💡 You can start the Spring Boot application later with:"
    echo "   cd spring-boot-app && mvn spring-boot:run"
fi
