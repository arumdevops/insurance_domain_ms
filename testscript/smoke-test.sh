#!/usr/bin/env bash
# Smoke test for customer-service (8081) and rating-service (8082).
# Creates test data. Run against a local POC only.
C=http://localhost:8081/api
R=http://localhost:8082/api
RUN=$(date +%s)          # 10 digits, keeps unique fields unique per run
PASS=0; FAIL=0

req() { # method url [json]
  local out
  out=$(curl -s -m 15 -w '\n%{http_code}' -X "$1" "$2" -H 'Content-Type: application/json' ${3:+-d "$3"})
  CODE=${out##*$'\n'}; BODY=${out%$'\n'*}
}
check() { # name expected_code [body_regex]
  if [[ $CODE == "$2" ]] && { [[ -z $3 ]] || grep -Eq "$3" <<<"$BODY"; }; then
    echo "PASS  $1"; PASS=$((PASS+1))
  else
    echo "FAIL  $1 (got HTTP $CODE) $BODY"; FAIL=$((FAIL+1))
  fi
}
id() { sed -n "s/.*\"$1\":\"\([^\"]*\)\".*/\1/p" <<<"$BODY"; }

echo "== Health"
req GET $C/actuator/health; check "customer health" 200 '"status":"UP"'
req GET $R/actuator/health; check "rating health"   200 '"status":"UP"'

echo "== Customer, driver, vehicle"
CUST="{\"firstName\":\"Test\",\"lastName\":\"User\",\"email\":\"t$RUN@example.com\",\"phone\":\"9999999999\",\"dateOfBirth\":\"1990-05-10\",\"addressJson\":\"{\\\"city\\\":\\\"Pune\\\"}\"}"
req POST $C/api/v1/customers "$CUST"; check "create customer" 201 customerId
CID=$(id customerId)
req GET $C/api/v1/customers/$CID; check "get customer by id" 200 "$CID"
req GET $C/api/v1/customers/email/t$RUN@example.com; check "get customer by email" 200 "$CID"
req POST $C/api/v1/customers/$CID/drivers "{\"licenseNumber\":\"DL$RUN\",\"licenseIssueDate\":\"2012-01-01\",\"dateOfBirth\":\"1990-05-10\"}"
check "add driver" 201 driverId
req POST $C/api/v1/customers/$CID/vehicles "{\"vin\":\"VINTEST$RUN\",\"make\":\"Honda\",\"model\":\"City\",\"year\":2022}"
check "add vehicle" 201 vehicleId
req GET $C/api/v1/customers/$CID/vehicles; check "list vehicles" 200 "VINTEST$RUN"
req POST $C/api/v1/customers '{"firstName":"","lastName":"X","email":"bad"}'; check "invalid input rejected" 400
req GET $C/api/v1/customers/00000000-0000-0000-0000-000000000000; check "unknown id is 404" 404
req POST $C/api/v1/customers "$CUST"; check "duplicate email (500 expected: no error handling)" 500

echo "== Rating rules"
mkrule() { # code type condition action priority
  RULE="{\"ruleCode\":\"$1_$RUN\",\"description\":\"$1\",\"type\":\"$2\",\"conditionExpression\":\"$3\",\"actionExpression\":\"$4\",\"priority\":$5,\"isActive\":true}"
  req POST $R/api/v1/rules "$RULE"; check "create rule $1" 201 ruleId
  RID=$(id ruleId)
  # A version is mandatory: evaluation fails for an active rule without one
  req POST $R/api/v1/rules/$RID/versions "{\"ruleId\":\"$RID\",\"versionNumber\":1,\"conditionExpression\":\"$3\",\"actionExpression\":\"$4\",\"effectiveFrom\":\"2026-01-01T00:00:00\"}"
  check "create version for $1" 201 versionId
  IDS+=("$RID"); BODIES+=("${RULE/\"isActive\":true/\"isActive\":false}")
}
IDS=(); BODIES=()
mkrule UNDER18 ELIGIBILITY        "driver.age < 18" "REJECT"         0
mkrule UNDER25 PREMIUM_ADJUSTMENT "driver.age < 25" "premium * 1.25" 1

eval_age() { req POST $R/api/v1/rules/evaluate/quote "{\"quoteId\":\"11111111-1111-1111-1111-111111111111\",\"attributes\":{\"driver.age\":$1}}"; }
eval_age 17; check "age 17 -> REJECT" 200 '"decision":"REJECT"'
eval_age 20; check "age 20 -> APPROVE with 1.25" 200 '"decision":"APPROVE".*"premiumAdjustmentFactor":1\.25'
eval_age 40; check "age 40 -> APPROVE with 1" 200 '"decision":"APPROVE".*"premiumAdjustmentFactor":1(\.0+)?[,}]'

# Deactivate this run's rules so factors do not stack on the next run
for i in "${!IDS[@]}"; do req PUT $R/api/v1/rules/${IDS[$i]} "${BODIES[$i]}"; check "deactivate test rule" 200; done

echo
echo "customerId=$CID"
echo "Passed: $PASS  Failed: $FAIL"
[[ $FAIL -eq 0 ]]
