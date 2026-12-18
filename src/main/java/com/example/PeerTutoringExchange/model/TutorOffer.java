package com.example.PeerTutoringExchange.model;

import jakarta.persistence.*;

public class TutorOffer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "offer_id", insertable = false)
    private Long offerId;

    @Column(name = "title", insertable = true, nullable = false)
    private String title;

    @Column(name = "description", insertable = true, nullable = false)
    private String description;

    @Column(name = "")
}
