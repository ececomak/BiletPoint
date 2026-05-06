package com.ece.eventticket.controller;

import com.ece.eventticket.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final EventService eventService;

    @GetMapping("/user/events")
    public String userEvents(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("events", eventService.searchEvents(keyword, null));
        model.addAttribute("keyword", keyword);
        return "user-events";
    }
}