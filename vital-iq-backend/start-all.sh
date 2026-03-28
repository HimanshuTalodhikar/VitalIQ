#!/bin/bash
BASE_DIR="/Users/himanshutalodhikar/Desktop/vital 3/vital-iq-backend"

cd "$BASE_DIR/config-server"
nohup mvn spring-boot:run > config.log 2>&1 &
echo "Starting config-server..."
sleep 15

cd "$BASE_DIR/discovery-server"
nohup mvn spring-boot:run > discovery.log 2>&1 &
echo "Starting discovery-server..."
sleep 15

cd "$BASE_DIR/api-gateway"
nohup mvn spring-boot:run > gateway.log 2>&1 &
echo "Starting api-gateway..."
sleep 10

for svc in user-service report-service analysis-service recommendation-service notification-service; do
  cd "$BASE_DIR/$svc"
  nohup mvn spring-boot:run > $svc.log 2>&1 &
  echo "Starting $svc..."
done
echo "All services started."
