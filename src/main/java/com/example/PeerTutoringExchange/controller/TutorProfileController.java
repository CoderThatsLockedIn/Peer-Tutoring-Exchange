package com.example.PeerTutoringExchange.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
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
import com.example.PeerTutoringExchange.dto.TutorProfilePatchRequest;
import com.example.PeerTutoringExchange.dto.TutorProfileReplaceRequest;
import com.example.PeerTutoringExchange.dto.TutorProfileResponse;
import com.example.PeerTutoringExchange.service.TutorProfileService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/profiles")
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
    public List<TutorProfileResponse> findAll() {
        return tutorProfileService.findAll();
    }

    // Declared before /{id} for clarity; Spring prefers the literal path anyway.
    @GetMapping("/search")
    public List<TutorProfileResponse> searchByTag(@RequestParam("tag") String tag) {
        return tutorProfileService.searchByTag(tag);
    }

    @GetMapping("/{id}")
    public TutorProfileResponse findById(@PathVariable Long id) {
        return tutorProfileService.findById(id);
    }

    @PutMapping("/{id}")
    public TutorProfileResponse replace(@PathVariable Long id,
            @Valid @RequestBody TutorProfileReplaceRequest request) {
        return tutorProfileService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TutorProfileResponse patch(@PathVariable Long id,
            @Valid @RequestBody TutorProfilePatchRequest request) {
        return tutorProfileService.patch(id, request);
    }
}
