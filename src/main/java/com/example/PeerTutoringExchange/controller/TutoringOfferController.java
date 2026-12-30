package com.example.PeerTutoringExchange.controller;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.PeerTutoringExchange.dto.TutoringOfferCreateRequest;
import com.example.PeerTutoringExchange.dto.TutoringOfferPageResponse;
import com.example.PeerTutoringExchange.dto.TutoringOfferPatchRequest;
import com.example.PeerTutoringExchange.dto.TutoringOfferReplaceRequest;
import com.example.PeerTutoringExchange.dto.TutoringOfferResponse;
import com.example.PeerTutoringExchange.service.TutoringOfferService;
import com.example.PeerTutoringExchange.validation.TrimmedSize;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/listings")
@Validated
public class TutoringOfferController {

    private final TutoringOfferService tutoringOfferService;

    public TutoringOfferController(TutoringOfferService tutoringOfferService) {
        this.tutoringOfferService = tutoringOfferService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutoringOfferResponse create(@Valid @RequestBody TutoringOfferCreateRequest request) {
        return tutoringOfferService.create(request);
    }

    @GetMapping
    public TutoringOfferPageResponse findAll(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size) {
        return tutoringOfferService.findAll(page, size);
    }

    @GetMapping("/search")
    public TutoringOfferPageResponse searchByTag(
            @RequestParam(name = "tag") @NotNull @TrimmedSize(min = 1, max = 40) String tag,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size) {
        return tutoringOfferService.searchByTag(tag, page, size);
    }

    @GetMapping("/by-owner/{ownerId}")
    public TutoringOfferPageResponse findByOwnerId(@PathVariable("ownerId") @Positive Long ownerId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size) {
        return tutoringOfferService.findByOwnerId(ownerId, page, size);
    }

    @GetMapping("/{id}")
    public TutoringOfferResponse findById(@PathVariable("id") @Positive Long id) {
        return tutoringOfferService.findById(id);
    }

    @PutMapping("/{id}")
    public TutoringOfferResponse replace(@PathVariable("id") @Positive Long id,
            @Valid @RequestBody TutoringOfferReplaceRequest request) {
        return tutoringOfferService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TutoringOfferResponse patch(@PathVariable("id") @Positive Long id,
            @Valid @RequestBody TutoringOfferPatchRequest request) {
        return tutoringOfferService.patch(id, request);
    }
}
