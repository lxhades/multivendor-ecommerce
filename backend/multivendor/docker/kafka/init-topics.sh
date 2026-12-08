#!/bin/bash
set -euo pipefail
# Match the topic names in the five Spring service configurations.
# *.dlt: dead-letter topic của order_service (xem KafkaConsumerErrorConfig).
for topic in product.inventory-init.v1 inventory.reserve.requested.v1 inventory.reservation.result.v1 inventory.release.requested.v1 order.shipped.v1 order.delivered.v1 settlement.paid.v1 shipping.status.v1 inventory.reservation.result.v1.dlt shipping.status.v1.dlt settlement.paid.v1.dlt payment.command.v1 payment.result.v1 payment.command.v1.dlt payment.result.v1.dlt; do
  timeout 60 /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:29092 --create --if-not-exists --topic "$topic" --partitions 1 --replication-factor 1
  timeout 60 /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:29092 --describe --topic "$topic"
done
