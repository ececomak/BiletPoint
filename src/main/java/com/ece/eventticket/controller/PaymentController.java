package com.ece.eventticket.controller;

import com.ece.eventticket.entity.Event;
import com.ece.eventticket.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/user/payment/{eventId}")
    public String paymentPage(@PathVariable Long eventId, Model model) {
        Event event = paymentService.getEvent(eventId);

        model.addAttribute("event", event);
        model.addAttribute("eventId", eventId);

        return "payment";
    }

    @PostMapping("/user/payment")
    public String processPayment(@RequestParam Long eventId,
                                 @RequestParam Integer quantity,
                                 @RequestParam String cardHolder,
                                 @RequestParam String cardNumber,
                                 @RequestParam String expiryDate,
                                 @RequestParam String cvv,
                                 Authentication authentication,
                                 Model model) {

        String username = authentication.getName();

        try {
            paymentService.processPayment(
                    username,
                    eventId,
                    quantity,
                    cardHolder,
                    cardNumber,
                    expiryDate,
                    cvv
            );
        } catch (RuntimeException e) {
            Event event = paymentService.getEvent(eventId);
            model.addAttribute("event", event);
            model.addAttribute("eventId", eventId);
            model.addAttribute("error", e.getMessage());
            return "payment";
        }

        return "redirect:/user/tickets";
    }
}