package com.ece.eventticket.repository;

import com.ece.eventticket.entity.Ticket;
import com.ece.eventticket.entity.TicketStatus;
import com.ece.eventticket.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByUser(User user);

    List<Ticket> findByEventId(Long eventId);

    boolean existsByPnrCode(String pnrCode);

    @Query("SELECT COALESCE(SUM(t.quantity), 0) FROM Ticket t WHERE t.event.id = :eventId AND t.status <> :status")
    Integer countSoldTicketsByEventId(Long eventId, TicketStatus status);

    @Query("SELECT COALESCE(SUM(t.totalAmount), 0) FROM Ticket t WHERE t.event.id = :eventId AND t.status <> :status")
    BigDecimal calculateRevenueByEventId(Long eventId, TicketStatus status);
}