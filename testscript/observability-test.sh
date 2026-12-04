#!/usr/bin/env bash
P=http://localhost:9090; PASS=0; FAIL=0
ok()  { echo "PASS  $1"; PASS=$((PASS+1)); }
bad() { echo "FAIL  $1"; FAIL=$((FAIL+1)); }
q() { curl -s -m 10 -G "$P/api/v1/query" --data-urlencode "query=$1"; }
curl -s -m 5 "$P/-/ready" >/dev/null || { echo "Prometheus unreachable"; exit 1; }
for job in policyflow-java api-gateway risk-service kafka; do
  q "count(up{job=\"$job\"}==1)" | grep -q '"value":\[' && ok "$job has healthy targets" || bad "$job has no healthy targets"
done
[[ $(curl -s -m 5 -o /dev/null -w '%{http_code}' localhost:3000/api/health) == 200 ]] && ok "grafana health" || bad "grafana health"
[[ $(curl -s -m 5 -o /dev/null -w '%{http_code}' localhost:16686/) == 200 ]] && ok "jaeger ui" || bad "jaeger ui"
q "http_server_requests_seconds_count" | grep -q '"result":\[{' && ok "http_server_requests metrics present" || bad "no http_server_requests metrics yet (send traffic first)"
echo "passed=$PASS failed=$FAIL"; [[ $FAIL -eq 0 ]]
