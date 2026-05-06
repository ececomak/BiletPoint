package com.ece.eventticket.controller;

import com.ece.eventticket.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class ImageController {

    private final EventService eventService;

    @GetMapping("/events/image/{id}")
    public ResponseEntity<byte[]> getEventImage(@PathVariable Long id) {
        byte[] image = eventService.getEventImage(id);

        if (image == null || image.length == 0) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(image);
    }
}