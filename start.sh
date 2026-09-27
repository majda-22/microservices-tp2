#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p .runtime
wait_for(){ for i in $(seq 1 90); do if curl -fsS "$1" >/dev/null 2>&1;then return;fi;sleep 2;done;echo "Service indisponible: $1" >&2;exit 1; }
start(){ java -Xms64m -Xmx256m -jar "$1/target/$1-1.0.0.jar" >".runtime/$1.log" 2>&1 & echo $! >".runtime/$1.pid"; }
trap 'bash stop.sh' ERR
start discovery-service;wait_for http://localhost:8761/actuator/health
start config-service;wait_for http://localhost:8889/actuator/health
for service in customer-service inventory-service billing-service;do start "$service";done
for port in 8281 8282 8283;do wait_for "http://localhost:$port/actuator/health";done
start gateway-service;wait_for http://localhost:8888/actuator/health
node frontend/serve.cjs >.runtime/frontend.log 2>&1 & echo $! >.runtime/frontend.pid
wait_for http://localhost:4200
printf 'Services démarrés. Interface : http://localhost:4200
'
