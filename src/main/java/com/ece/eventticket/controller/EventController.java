package com.ece.eventticket.controller;

import com.ece.eventticket.entity.Event;
import com.ece.eventticket.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/events")
public class EventController {

    private final EventService eventService;

    @GetMapping
    public String listEvents(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("events", eventService.searchEvents(keyword, null));
        model.addAttribute("keyword", keyword);
        model.addAttribute("soldCounts", eventService.getSoldTicketCounts());
        model.addAttribute("revenues", eventService.getEventRevenues());
        return "events";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("event", new Event());
        model.addAttribute("today", LocalDate.now());
        return "event-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Event event = eventService.getEventById(id);
        model.addAttribute("event", event);
        model.addAttribute("today", LocalDate.now());
        return "event-form";
    }

    @PostMapping("/save")
    public String saveEvent(@ModelAttribute Event event,
                            @RequestParam("imageFile") MultipartFile imageFile,
                            Model model) {

        if (event.getEventDate().isBefore(LocalDate.now())) {
            model.addAttribute("error", "Geçmiş tarihli etkinlik oluşturamazsınız.");
            model.addAttribute("event", event);
            model.addAttribute("today", LocalDate.now());
            return "event-form";
        }

        if ((imageFile == null || imageFile.isEmpty()) && event.getId() == null) {
            model.addAttribute("error", "Etkinlik görseli zorunludur.");
            model.addAttribute("event", event);
            model.addAttribute("today", LocalDate.now());
            return "event-form";
        }

        try {
            eventService.saveEventWithImage(event, imageFile);
        } catch (Exception e) {
            model.addAttribute("error", "Görsel yüklenirken hata oluştu.");
            model.addAttribute("event", event);
            model.addAttribute("today", LocalDate.now());
            return "event-form";
        }

        return "redirect:/admin/events";
    }

    @GetMapping("/delete/{id}")
    public String deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return "redirect:/admin/events";
    }
}