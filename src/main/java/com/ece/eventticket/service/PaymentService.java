package com.ece.eventticket.service;

import com.ece.eventticket.entity.*;
import com.ece.eventticket.repository.EventRepository;
import com.ece.eventticket.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final TicketService ticketService;
    private final EventRepository eventRepository;

    public Event getEvent(Long eventId) {
        return eventRepository.findById(eventId).orElseThrow();
    }

    public void processPayment(String username,
                               Long eventId,
                               Integer quantity,
                               String cardHolder,
                               String cardNumber,
                               String expiryDate,
                               String cvv) {

        validatePayment(quantity, cardHolder, cardNumber, expiryDate, cvv);

        Event event = eventRepository.findById(eventId).orElseThrow();
        BigDecimal amount = event.getTicketPrice().multiply(BigDecimal.valueOf(quantity));

        Ticket ticket = ticketService.createTicket(username, eventId, quantity);

        String masked = "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);

        Payment payment = Payment.builder()
                .cardHolderName(cardHolder)
                .maskedCardNumber(masked)
                .amount(amount)
                .paymentDate(LocalDateTime.now())
                .status("SUCCESS")
                .ticket(ticket)
                .build();

        paymentRepository.save(payment);
    }

    private void validatePayment(Integer quantity,
                                 String cardHolder,
                                 String cardNumber,
                                 String expiryDate,
                                 String cvv) {

        if (quantity == null || quantity < 1 || quantity > 10) {
            throw new RuntimeException("Bilet adedi 1 ile 10 arasında olmalıdır.");
        }

        if (cardHolder == null || cardHolder.trim().length() < 3) {
            throw new RuntimeException("Kart sahibi adı geçerli değildir.");
        }

        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new RuntimeException("Kart numarası 16 haneli olmalıdır.");
        }

        if (cvv == null || !cvv.matches("\\d{3}")) {
            throw new RuntimeException("CVV 3 haneli olmalıdır.");
        }

        if (expiryDate == null || !expiryDate.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new RuntimeException("Son kullanma tarihi MM/YY formatında olmalıdır.");
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yy");
            YearMonth expiry = YearMonth.parse(expiryDate, formatter);

            if (expiry.isBefore(YearMonth.now())) {
                throw new RuntimeException("Kartın son kullanma tarihi geçmiş olamaz.");
            }
        } catch (DateTimeParseException e) {
            throw new RuntimeException("Son kullanma tarihi geçerli değildir.");
        }
    }
}