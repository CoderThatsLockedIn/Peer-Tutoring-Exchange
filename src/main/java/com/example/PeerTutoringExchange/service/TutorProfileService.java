package com.example.PeerTutoringExchange.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.PeerTutoringExchange.dto.TutorProfileCreateRequest;
import com.example.PeerTutoringExchange.dto.TutorProfilePageResponse;
import com.example.PeerTutoringExchange.dto.TutorProfilePatchRequest;
import com.example.PeerTutoringExchange.dto.TutorProfileReplaceRequest;
import com.example.PeerTutoringExchange.dto.TutorProfileResponse;
import com.example.PeerTutoringExchange.exception.DuplicateTutorProfileEmailException;
import com.example.PeerTutoringExchange.exception.InvalidRequestException;
import com.example.PeerTutoringExchange.exception.TutorProfileNotFoundException;
import com.example.PeerTutoringExchange.model.TutorProfile;
import com.example.PeerTutoringExchange.repository.TutorProfileRepository;

@Service
@Transactional
public class TutorProfileService {

    private final TutorProfileRepository repository;

    public TutorProfileService(TutorProfileRepository repository) {
        this.repository = repository;
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        requireBody(request);
        String email = request.getEmail().trim();
        ensureEmailAvailable(email, null);
        TutorProfile profile = new TutorProfile();
        apply(profile, request.getName(), email, request.getBio(), request.getTags());
        return toResponse(save(profile));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse findAll(int page, int size) {
        return toPage(repository.findAll(pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        requireBody(request);
        TutorProfile profile = getOrThrow(id);
        String email = request.getEmail().trim();
        ensureEmailAvailable(email, id);
        apply(profile, request.getName(), email, request.getBio(), request.getTags());
        return toResponse(save(profile));
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        requireBody(request);
        Map<String, String> nulls = new LinkedHashMap<>();
        if (request.hasName() && request.getName() == null) nulls.put("name", "must not be null");
        if (request.hasEmail() && request.getEmail() == null) nulls.put("email", "must not be null");
        if (request.hasBio() && request.getBio() == null) nulls.put("bio", "must not be null");
        if (request.hasTags() && request.getTags() == null) nulls.put("tags", "must not be null");
        if (!nulls.isEmpty()) {
            throw new InvalidRequestException("Required fields must not be null", nulls);
        }

        TutorProfile profile = getOrThrow(id);
        if (request.hasEmail()) {
            String email = request.getEmail().trim();
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.hasName()) profile.setName(request.getName().trim());
        if (request.hasBio()) profile.setBio(request.getBio().trim());
        if (request.hasTags()) setTags(profile, request.getTags());
        return toResponse(save(profile));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse searchByTag(String tag, int page, int size) {
        if (tag == null || tag.isBlank()) {
            throw new InvalidRequestException("tag must not be blank");
        }
        return toPage(repository.findDistinctByTag(tag.trim(), pageable(page, size)));
    }

    // ---- helpers ----

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "tutorId"));
    }

    private void requireBody(Object request) {
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
    }

    private TutorProfile getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TutorProfileNotFoundException("Tutor profile not found with id " + id));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getTutorId().equals(currentId)) {
                throw new DuplicateTutorProfileEmailException("Email already in use: " + email);
            }
        });
    }

    private TutorProfile save(TutorProfile profile) {
        try {
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateTutorProfileEmailException("Email already in use: " + profile.getEmail());
        }
    }

    private void apply(TutorProfile profile, String name, String email, String bio, List<String> tags) {
        profile.setName(name.trim());
        profile.setEmail(email);
        profile.setBio(bio.trim());
        setTags(profile, tags);
    }

    private void setTags(TutorProfile profile, List<String> tags) {
        List<String> cleaned = new ArrayList<>();
        for (String tag : tags) {
            cleaned.add(tag.trim());
        }
        profile.getTags().clear();
        profile.getTags().addAll(cleaned);
    }

    private TutorProfileResponse toResponse(TutorProfile p) {
        return new TutorProfileResponse(p.getTutorId(), p.getName(), p.getEmail(), p.getBio(),
                new ArrayList<>(p.getTags()));
    }

    private TutorProfilePageResponse toPage(Page<TutorProfile> page) {
        return new TutorProfilePageResponse(page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),
                page.isFirst(), page.isLast());
    }
}
