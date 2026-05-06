package com.ece.eventticket.service;

import com.ece.eventticket.entity.*;
import com.ece.eventticket.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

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
                .pnrCode(generateUniquePnr())
                .status(TicketStatus.ACTIVE)
                .build();

        return ticketRepository.save(ticket);
    }

    public List<Ticket> getTicketsByUsername(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();

        List<Ticket> tickets = ticketRepository.findByUser(user);

        for (Ticket ticket : tickets) {
            boolean updated = false;

            if (ticket.getPnrCode() == null || ticket.getPnrCode().isBlank()) {
                ticket.setPnrCode(generateUniquePnr());
                updated = true;
            }

            if (ticket.getStatus() == TicketStatus.ACTIVE
                    && ticket.getEvent().getEventDate().isBefore(LocalDate.now())) {
                ticket.setStatus(TicketStatus.EXPIRED);
                updated = true;
            }

            if (updated) {
                ticketRepository.save(ticket);
            }
        }

        return tickets;
    }

    public Ticket getTicketByIdForUser(Long ticketId, String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow();

        if (!Objects.equals(ticket.getUser().getId(), user.getId())) {
            throw new RuntimeException("Bu bileti görüntüleme yetkiniz yok.");
        }

        boolean updated = false;

        if (ticket.getPnrCode() == null || ticket.getPnrCode().isBlank()) {
            ticket.setPnrCode(generateUniquePnr());
            updated = true;
        }

        if (ticket.getStatus() == TicketStatus.ACTIVE
                && ticket.getEvent().getEventDate().isBefore(LocalDate.now())) {
            ticket.setStatus(TicketStatus.EXPIRED);
            updated = true;
        }

        if (updated) {
            ticketRepository.save(ticket);
        }

        return ticket;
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

    private String generateUniquePnr() {
        String pnr;
        do {
            pnr = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8)
                    .toUpperCase(Locale.ROOT);
        } while (ticketRepository.existsByPnrCode(pnr));

        return pnr;
    }
}