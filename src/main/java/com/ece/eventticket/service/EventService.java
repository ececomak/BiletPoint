package com.ece.eventticket.service;

import com.ece.eventticket.entity.Event;
import com.ece.eventticket.entity.Ticket;
import com.ece.eventticket.entity.TicketStatus;
import com.ece.eventticket.repository.EventRepository;
import com.ece.eventticket.repository.TicketRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;

    public List<Event> getAllEvents() {
        return eventRepository.findByDeletedFalse();
    }

    public List<Event> searchEvents(String keyword) {
        return searchEvents(keyword, null);
    }

    public List<Event> searchEvents(String keyword, String city) {
        String normalizedKeyword = keyword == null ? null : keyword.trim();
        String normalizedCity = city == null ? null : city.trim();
        return eventRepository.searchForUserAndAdmin(normalizedKeyword, normalizedCity);
    }

    public List<String> getAvailableCities() {
        return eventRepository.findDistinctCitiesByDeletedFalse();
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id).orElseThrow();
    }

    public Event saveEvent(Event event) {
        return eventRepository.save(event);
    }

    public Event saveEventWithImage(Event event, MultipartFile imageFile) throws IOException {

        if (imageFile != null && !imageFile.isEmpty()) {
            event.setImage(imageFile.getBytes());
        } else if (event.getId() != null) {
            Event existingEvent = getEventById(event.getId());
            event.setImage(existingEvent.getImage());
            event.setDeleted(existingEvent.isDeleted());
        }

        return eventRepository.save(event);
    }

    public byte[] getEventImage(Long id) {
        Event event = getEventById(id);
        return event.getImage();
    }

    @Transactional
    public void deleteEvent(Long id) {
        Event event = getEventById(id);

        List<Ticket> tickets = ticketRepository.findByEventId(id);

        for (Ticket ticket : tickets) {
            ticket.setStatus(TicketStatus.CANCELLED);
            ticket.setCancellationReason("Etkinlik admin tarafından iptal edildi.");
            ticketRepository.save(ticket);
        }

        event.setDeleted(true);
        eventRepository.save(event);
    }

    public Map<Long, Integer> getSoldTicketCounts() {
        Map<Long, Integer> soldCounts = new HashMap<>();

        for (Event event : eventRepository.findByDeletedFalse()) {
            Integer soldCount = ticketRepository.countSoldTicketsByEventId(
                    event.getId(),
                    TicketStatus.CANCELLED
            );

            soldCounts.put(event.getId(), soldCount);
        }

        return soldCounts;
    }

    public Map<Long, BigDecimal> getEventRevenues() {
        Map<Long, BigDecimal> revenues = new HashMap<>();

        for (Event event : eventRepository.findByDeletedFalse()) {
            BigDecimal revenue = ticketRepository.calculateRevenueByEventId(
                    event.getId(),
                    TicketStatus.CANCELLED
            );

            revenues.put(event.getId(), revenue);
        }

        return revenues;
    }
}