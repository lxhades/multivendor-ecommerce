package com.payment_service.adapter.out.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

interface InboxRepository extends JpaRepository<InboxEntity, String> {
}
