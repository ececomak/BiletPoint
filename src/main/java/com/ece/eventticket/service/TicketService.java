package com.ece.eventticket.service;

import com.ece.eventticket.entity.*;
import com.ece.eventticket.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public Ticket createTicket(String username, Long eventId, Integer quantity) {
        User user = userRepository.findByUsername(username).orElseThrow();
        Event event = eventRepository.findById(eventId).orElseThrow();

        BigDecimal totalAmount = event.getTicketPrice().multiply(BigDecimal.valueOf(quantity));

        Ticket ticket = Ticket.builder()
                .user(user)
                .event(event)
                .purchaseDate(LocalDateTime.now())
                .quantity(quantity)
                .totalAmount(totalAmount)
                .status(TicketStatus.ACTIVE)
                .build();

        return ticketRepository.save(ticket);
    }

    public List<Ticket> getTicketsByUsername(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();

        List<Ticket> tickets = ticketRepository.findByUser(user);

        for (Ticket ticket : tickets) {
            if (ticket.getStatus() == TicketStatus.ACTIVE
                    && ticket.getEvent().getEventDate().isBefore(LocalDate.now())) {
                ticket.setStatus(TicketStatus.EXPIRED);
                ticketRepository.save(ticket);
            }
        }

        return tickets;
    }

    public void cancelTicket(Long ticketId, String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow();

        if (!ticket.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Bu bileti iptal etme yetkiniz yok.");
        }

        if (ticket.getStatus() == TicketStatus.ACTIVE) {
            ticket.setStatus(TicketStatus.CANCELLED);
            ticketRepository.save(ticket);
        }
    }
}