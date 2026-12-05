#!/usr/bin/env bash
# Quote -> bind -> activate -> endorse flow for policy-service (8080). Needs customer-service (8081). Local POC only.
Q=http://localhost:8080/api/api/v1/quotes
P=http://localhost:8080/api/api/v1/policies
PASS=0; FAIL=0

req() { local out
  out=$(curl -s -m 15 -w '\n%{http_code}' -X "$1" "$2" -H 'Content-Type: application/json' ${3:+-d "$3"})
  CODE=${out##*$'\n'}; BODY=${out%$'\n'*}; }
check() {
  if [[ $CODE == "$2" ]] && { [[ -z $3 ]] || grep -Eq "$3" <<<"$BODY"; }; then echo "PASS  $1"; PASS=$((PASS+1))
  else echo "FAIL  $1 (got HTTP $CODE) $BODY"; FAIL=$((FAIL+1)); fi; }
id() { sed -n "s/.*\"$1\":\"\([^\"]*\)\".*/\1/p" <<<"$BODY"; }

req GET http://localhost:8080/api/actuator/health; check "health" 200 '"status":"UP"'
RUN=$(date +%s)
CUST="{\"firstName\":\"Test\",\"lastName\":\"User\",\"email\":\"pt$RUN@example.com\",\"phone\":\"9999999999\",\"dateOfBirth\":\"1990-05-10\",\"addressJson\":\"{\\\"city\\\":\\\"Pune\\\"}\"}"
req POST http://localhost:8081/api/api/v1/customers "$CUST"; check "create customer" 201 customerId; CID=$(id customerId)
req POST $Q '{"customerId":"22222222-2222-2222-2222-222222222222","premiumAmount":1000.00,"effectiveDate":"2026-01-01","expirationDate":"2027-01-01"}'
check "quote for unknown customer is rejected" 422
req POST $Q "{\"customerId\":\"$CID\",\"premiumAmount\":1000.00,\"effectiveDate\":\"2026-01-01\",\"expirationDate\":\"2027-01-01\"}"
check "create quote" 201 '"status":"QUOTED"'; QID=$(id quoteId)
req POST $Q/$QID/bind;     check "bind before approval is rejected" 409
req POST $Q/$QID/submit;   check "submit"  200 UNDERWRITING
req POST $Q/$QID/approve;  check "approve" 200 APPROVED
req POST $Q/$QID/bind;     check "bind"    200 '"status":"BOUND"'; PID=$(id policyId)
req POST $P/$PID/activate; check "activate" 200 ACTIVE
req POST $P/$PID/endorsements '{"type":"COVERAGE_CHANGE","premiumChange":150.00,"effectiveDate":"2026-06-01","description":"test"}'
check "endorse" 201 endorsementId
req GET $P/$PID/versions;                     check "two versions, new premium 1150" 200 '"versionNumber":2.*1150'
req GET "$P/$PID/versions/as-of?date=2026-03-01"; check "as-of before change is version 1" 200 '"versionNumber":1'
req POST $P/$PID/cancel;   check "cancel" 200 CANCELLED

echo "Passed: $PASS  Failed: $FAIL"; [[ $FAIL -eq 0 ]]
