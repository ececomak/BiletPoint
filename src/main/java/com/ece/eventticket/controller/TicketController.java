package com.ece.eventticket.controller;

import com.ece.eventticket.entity.Ticket;
import com.ece.eventticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/user/tickets")
    public String myTickets(Authentication authentication, Model model) {
        String username = authentication.getName();
        model.addAttribute("tickets", ticketService.getTicketsByUsername(username));
        return "user-tickets";
    }

    @GetMapping("/user/tickets/{id}")
    public String ticketDetail(@PathVariable Long id, Authentication authentication, Model model) {
        String username = authentication.getName();
        Ticket ticket = ticketService.getTicketByIdForUser(id, username);
        model.addAttribute("ticket", ticket);
        return "ticket-detail";
    }

    @GetMapping("/user/tickets/cancel/{id}")
    public String cancelTicket(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        ticketService.cancelTicket(id, username);
        return "redirect:/user/tickets";
    }
}