package com.ece.eventticket.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private String venue;

    private String city;

    private LocalDate eventDate;

    private String category;

    @Column(nullable = false)
    private BigDecimal ticketPrice;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] image;

    private boolean deleted;
}