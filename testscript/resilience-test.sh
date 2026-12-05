#!/usr/bin/env bash
# Failure injection: stops customer-service, checks quotes fail fast with 503 and the breaker opens, then recovers.
# Run from the repo root (uses docker compose). Local POC only.
Q=http://localhost:8080/api/api/v1/quotes
PASS=0; FAIL=0
ok()  { echo "PASS  $1"; PASS=$((PASS+1)); }
bad() { echo "FAIL  $1"; FAIL=$((FAIL+1)); }
quote() { curl -s -m 20 -o /dev/null -w '%{http_code}' -X POST $Q -H 'Content-Type: application/json' \
  -d '{"customerId":"22222222-2222-2222-2222-222222222222","premiumAmount":1000,"effectiveDate":"2026-01-01","expirationDate":"2027-01-01"}'; }
breaker_open() { curl -s -m 10 http://localhost:8080/api/actuator/prometheus \
  | grep -E 'resilience4j_circuitbreaker_state\{[^}]*name="customerClient"[^}]*state="open"[^}]*\} 1\.0' >/dev/null; }

trap 'docker compose start customer-service >/dev/null 2>&1' EXIT
echo "== stopping customer-service"
docker compose stop customer-service >/dev/null

for i in 1 2 3 4 5 6; do CODE=$(quote); [[ $CODE == 503 ]] || break; done
[[ $CODE == 503 ]] && ok "quotes return 503 while customer-service is down" || bad "expected 503, got $CODE"
breaker_open && ok "circuit breaker is open" || bad "circuit breaker did not open"
START=$(date +%s%N); CODE=$(quote); MS=$(( ($(date +%s%N)-START)/1000000 ))
[[ $CODE == 503 && $MS -lt 500 ]] && ok "open breaker fails fast (${MS}ms)" || bad "expected fast 503, got $CODE in ${MS}ms"

echo "== starting customer-service"
docker compose start customer-service >/dev/null
for i in $(seq 1 40); do curl -s -m 3 http://localhost:8081/api/actuator/health | grep -q '"status":"UP"' && break; sleep 3; done
# breaker moves to half-open after 15s; unknown customer then answers 422 once calls succeed again
for i in $(seq 1 20); do CODE=$(quote); [[ $CODE == 422 ]] && break; sleep 3; done
[[ $CODE == 422 ]] && ok "recovered after customer-service restart" || bad "did not recover (last HTTP $CODE)"

echo "Passed: $PASS  Failed: $FAIL"; [[ $FAIL -eq 0 ]]
