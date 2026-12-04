#!/usr/bin/env bash
# File and read a claim on claims-service (8083). Local POC only.
H=http://localhost:8083/api
C=$H/api/v1/claims
PASS=0; FAIL=0

req() { local out
  out=$(curl -s -m 15 -w '\n%{http_code}' -X "$1" "$2" -H 'Content-Type: application/json' ${3:+-d "$3"})
  CODE=${out##*$'\n'}; BODY=${out%$'\n'*}; }
check() {
  if [[ $CODE == "$2" ]] && { [[ -z $3 ]] || grep -Eq "$3" <<<"$BODY"; }; then echo "PASS  $1"; PASS=$((PASS+1))
  else echo "FAIL  $1 (got HTTP $CODE) $BODY"; FAIL=$((FAIL+1)); fi; }

claim() { echo "{\"policyId\":\"33333333-3333-3333-3333-333333333333\",\"customerId\":\"22222222-2222-2222-2222-222222222222\",\"incidentDate\":\"$1\",\"incidentDescription\":\"rear bumper damage\",\"claimedAmount\":$2}"; }

req GET $H/actuator/health; check "health" 200 '"status":"UP"'
req POST $C "$(claim 2026-11-01 2500.50)"; check "file claim" 200 '"status":"SUBMITTED"'
CID=$(sed -n 's/.*"claimId":"\([^"]*\)".*/\1/p' <<<"$BODY")
req GET $C/$CID; check "get claim" 200 "$CID"
req GET $C/00000000-0000-0000-0000-000000000000; check "unknown claim is 404" 404
req POST $C '{}';                          check "empty body rejected" 400
req POST $C "$(claim 2026-11-01 -5)";      check "negative amount rejected" 400
req POST $C "$(claim 2099-01-01 100)";     check "future incident date rejected" 400

echo "claimId=$CID"
echo "Passed: $PASS  Failed: $FAIL"; [[ $FAIL -eq 0 ]]
