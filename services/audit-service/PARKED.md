# audit-service: parked

Not part of the SentinelOps AI scope (see docs/adr/009-scope-lock-and-resource-budget.md).
It is removed from `docker-compose.yml`, the gateway routes and the Prometheus targets.
The source is kept for reference only and does not compile: the consumer imports other
services' event classes and `ProcessedEventDto` / `ProcessedEventMapper` do not exist.
If it is revived, parse Kafka JSON generically instead of importing other services' classes.
