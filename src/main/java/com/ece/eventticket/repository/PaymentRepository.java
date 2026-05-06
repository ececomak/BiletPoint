package com.ece.eventticket.repository;

import com.ece.eventticket.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Modifying
    @Query("DELETE FROM Payment p WHERE p.ticket.event.id = :eventId")
    void deletePaymentsByEventId(Long eventId);
}