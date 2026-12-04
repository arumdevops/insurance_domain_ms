#!/usr/bin/env bash
# Routing and correlation ID through the gateway (8090). Run from the repo folder. Local POC only.
G=http://localhost:8090
RUN=$(date +%s)
CORR=$(printf '00000000-0000-4000-8000-%012d' "$RUN")
HDR=$(mktemp); trap 'rm -f "$HDR"' EXIT
PASS=0; FAIL=0

req() { # method path [json] [correlation-id]
  local out
  out=$(curl -s -m 20 -D "$HDR" -w '\n%{http_code}' -X "$1" "$G$2" -H 'Content-Type: application/json' \
        ${4:+-H "X-Correlation-ID: $4"} ${3:+-d "$3"})
  CODE=${out##*$'\n'}; BODY=${out%$'\n'*}; }
ok()  { echo "PASS  $1"; PASS=$((PASS+1)); }
bad() { echo "FAIL  $1 ${2:-}"; FAIL=$((FAIL+1)); }
check() {
  if [[ $CODE == "$2" ]] && { [[ -z $3 ]] || grep -Eq "$3" <<<"$BODY"; }; then ok "$1"
  else bad "$1" "(got HTTP $CODE) $BODY"; fi; }
id() { sed -n "s/.*\"$1\":\"\([^\"]*\)\".*/\1/p" <<<"$BODY"; }
logged() { # service
  if docker compose logs --since 5m "$1" 2>/dev/null | grep -q "$CORR"; then ok "$1 logged the correlation ID"
  else bad "$1 log is missing the correlation ID"; fi; }

req GET /actuator/health; check "gateway health" 200 '"status":"UP"'

req POST /api/customers "{\"firstName\":\"Gate\",\"lastName\":\"Way\",\"email\":\"gw$RUN@example.com\"}" "$CORR"
check "customers route: create" 201 customerId; CID=$(id customerId)
if grep -iq "x-correlation-id: $CORR" "$HDR"; then ok "caller's correlation ID returned"; else bad "correlation ID not returned"; fi
if [[ $(grep -ic '^x-correlation-id:' "$HDR") == 1 ]]; then ok "header returned once"; else bad "header missing or duplicated"; fi

req GET /api/customers/$CID; check "customers route: get" 200 "$CID"
if grep -iEq '^x-correlation-id: [0-9a-f-]{36}' "$HDR"; then ok "correlation ID generated when absent"; else bad "no correlation ID generated"; fi

req GET /api/rules; check "rules route" 200
req POST /api/quotes "{\"customerId\":\"$CID\",\"premiumAmount\":1000,\"effectiveDate\":\"2026-01-01\",\"expirationDate\":\"2027-01-01\"}" "$CORR"
check "quotes route" 201 quoteId; QID=$(id quoteId)
for step in submit approve bind; do req POST /api/quotes/$QID/$step "" "$CORR"; check "quote $step" 200; done
PID=$(id policyId)
req GET /api/policies/$PID; check "policies route" 200 "$PID"
req POST /api/claims "{\"policyId\":\"$PID\",\"customerId\":\"$CID\",\"incidentDate\":\"2026-11-01\",\"claimedAmount\":500}" "$CORR"
check "claims route" 200 claimId

sleep 3
for s in api-gateway customer-service policy-service claims-service; do logged $s; done
for t in customer.events policy.events claim.events; do
  if docker compose exec -T kafka kafka-console-consumer --bootstrap-server kafka:9092 --topic $t \
       --from-beginning --timeout-ms 8000 2>/dev/null | grep -q "$CORR"; then ok "$t carries the correlation ID"
  else bad "$t is missing the correlation ID"; fi
done

echo "correlationId=$CORR"
echo "Passed: $PASS  Failed: $FAIL"; [[ $FAIL -eq 0 ]]
