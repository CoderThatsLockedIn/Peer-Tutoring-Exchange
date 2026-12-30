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

import com.example.PeerTutoringExchange.dto.TutorProfileCreateRequest;
import com.example.PeerTutoringExchange.dto.TutorProfilePageResponse;
import com.example.PeerTutoringExchange.dto.TutorProfilePatchRequest;
import com.example.PeerTutoringExchange.dto.TutorProfileReplaceRequest;
import com.example.PeerTutoringExchange.dto.TutorProfileResponse;
import com.example.PeerTutoringExchange.service.TutorProfileService;
import com.example.PeerTutoringExchange.validation.TrimmedSize;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/profiles")
@Validated
public class TutorProfileController {

    private final TutorProfileService tutorProfileService;

    public TutorProfileController(TutorProfileService tutorProfileService) {
        this.tutorProfileService = tutorProfileService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutorProfileResponse create(@Valid @RequestBody TutorProfileCreateRequest request) {
        return tutorProfileService.create(request);
    }

    @GetMapping
    public TutorProfilePageResponse findAll(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size) {
        return tutorProfileService.findAll(page, size);
    }

    @GetMapping("/search")
    public TutorProfilePageResponse searchByTag(
            @RequestParam(name = "tag") @NotNull @TrimmedSize(min = 1, max = 40) String tag,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size) {
        return tutorProfileService.searchByTag(tag, page, size);
    }

    @GetMapping("/{id}")
    public TutorProfileResponse findById(@PathVariable("id") @Positive Long id) {
        return tutorProfileService.findById(id);
    }

    @PutMapping("/{id}")
    public TutorProfileResponse replace(@PathVariable("id") @Positive Long id,
            @Valid @RequestBody TutorProfileReplaceRequest request) {
        return tutorProfileService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TutorProfileResponse patch(@PathVariable("id") @Positive Long id,
            @Valid @RequestBody TutorProfilePatchRequest request) {
        return tutorProfileService.patch(id, request);
    }
}
