#!/usr/bin/env bash
# File and read claims on claims-service (8083). Needs customer-service (8081) and policy-service (8080). Local POC only.
H=http://localhost:8083/api
C=$H/api/v1/claims
CU=http://localhost:8081/api/api/v1/customers
Q=http://localhost:8080/api/api/v1/quotes
P=http://localhost:8080/api/api/v1/policies
RUN=$(date +%s)
PASS=0; FAIL=0

req() { local out
  out=$(curl -s -m 15 -w '\n%{http_code}' -X "$1" "$2" -H 'Content-Type: application/json' ${3:+-d "$3"})
  CODE=${out##*$'\n'}; BODY=${out%$'\n'*}; }
check() {
  if [[ $CODE == "$2" ]] && { [[ -z $3 ]] || grep -Eq "$3" <<<"$BODY"; }; then echo "PASS  $1"; PASS=$((PASS+1))
  else echo "FAIL  $1 (got HTTP $CODE) $BODY"; FAIL=$((FAIL+1)); fi; }
id() { sed -n "s/.*\"$1\":\"\([^\"]*\)\".*/\1/p" <<<"$BODY"; }

claim() { echo "{\"policyId\":\"$1\",\"customerId\":\"$2\",\"incidentDate\":\"$3\",\"incidentDescription\":\"rear bumper damage\",\"claimedAmount\":$4}"; }

# Creates a customer and a bound policy; sets CID and PID.
make_policy() {
  CUST="{\"firstName\":\"Test\",\"lastName\":\"User\",\"email\":\"ct$RUN$1@example.com\",\"phone\":\"9999999999\",\"dateOfBirth\":\"1990-05-10\",\"addressJson\":\"{\\\"city\\\":\\\"Pune\\\"}\"}"
  req POST $CU "$CUST"; CID=$(id customerId)
  req POST $Q "{\"customerId\":\"$CID\",\"premiumAmount\":1000,\"effectiveDate\":\"2026-01-01\",\"expirationDate\":\"2027-01-01\"}"; QID=$(id quoteId)
  for step in submit approve bind; do req POST $Q/$QID/$step; done
  PID=$(id policyId)
}

req GET $H/actuator/health; check "health" 200 '"status":"UP"'
make_policy a; [[ -n $CID && -n $PID ]] && echo "PASS  setup customer=$CID policy=$PID" && PASS=$((PASS+1)) || { echo "FAIL  setup (customer/policy not created)"; FAIL=$((FAIL+1)); }

req POST $C "$(claim $PID $CID 2026-11-01 2500.50)"; check "file claim" 200 '"status":"SUBMITTED"'
CLAIM=$(id claimId)
req GET $C/$CLAIM; check "get claim" 200 "$CLAIM"
req GET $C/00000000-0000-0000-0000-000000000000; check "unknown claim is 404" 404
req POST $C '{}';                                        check "empty body rejected" 400
req POST $C "$(claim $PID $CID 2026-11-01 -5)";          check "negative amount rejected" 400
req POST $C "$(claim $PID $CID 2099-01-01 100)";         check "future incident date rejected" 400

echo "== cross-service validation"
req POST $C "$(claim 33333333-3333-3333-3333-333333333333 $CID 2026-11-01 100)"; check "unknown policy is rejected" 422
req POST $C "$(claim $PID 22222222-2222-2222-2222-222222222222 2026-11-01 100)"; check "policy of another customer is rejected" 422
req POST $P/$PID/activate; req POST $P/$PID/cancel
req POST $C "$(claim $PID $CID 2026-11-01 100)"; check "cancelled policy is rejected" 422

echo "claimId=$CLAIM"
echo "Passed: $PASS  Failed: $FAIL"; [[ $FAIL -eq 0 ]]
