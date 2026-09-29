#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p .runtime
wait_for(){ for i in $(seq 1 90); do if curl -fsS "$1" >/dev/null 2>&1;then return;fi;sleep 2;done;echo "Service indisponible: $1" >&2;exit 1; }
start(){
 if [ -f ".runtime/$1.pid" ];then
  pid=$(cat ".runtime/$1.pid")
  if kill -0 "$pid" 2>/dev/null;then
   cmd=$(tr '\0' ' ' <"/proc/$pid/cmdline" 2>/dev/null || true)
   if [ -n "$cmd" ];then
    case "$cmd" in *"$1/target/$1-1.0.0.jar"*) return;; esac
    echo "PID occupé par un autre processus : $pid" >&2;return 1
   fi
  fi
 fi
 java -Xms64m -Xmx256m -jar "$1/target/$1-1.0.0.jar" >".runtime/$1.log" 2>&1 & echo $! >".runtime/$1.pid"
}
trap 'bash stop.sh' ERR
start discovery-service;wait_for http://localhost:8761/actuator/health
if [ ! -d .runtime/config-source/.git ];then git clone --no-hardlinks . .runtime/config-source;fi
start config-service;wait_for http://localhost:8889/actuator/health
for service in customer-service inventory-service billing-service;do start "$service";done
for port in 8281 8282 8283;do wait_for "http://localhost:$port/actuator/health";done
start gateway-service;wait_for http://localhost:8888/actuator/health
node frontend/serve.cjs >.runtime/frontend.log 2>&1 & echo $! >.runtime/frontend.pid
wait_for http://localhost:4200
printf 'Services démarrés. Interface : http://localhost:4200
'
