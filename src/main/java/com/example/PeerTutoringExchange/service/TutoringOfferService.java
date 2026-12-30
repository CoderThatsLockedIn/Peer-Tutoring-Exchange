package com.example.PeerTutoringExchange.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.PeerTutoringExchange.dto.TutoringOfferCreateRequest;
import com.example.PeerTutoringExchange.dto.TutoringOfferPageResponse;
import com.example.PeerTutoringExchange.dto.TutoringOfferPatchRequest;
import com.example.PeerTutoringExchange.dto.TutoringOfferReplaceRequest;
import com.example.PeerTutoringExchange.dto.TutoringOfferResponse;
import com.example.PeerTutoringExchange.exception.InvalidRequestException;
import com.example.PeerTutoringExchange.exception.TutorProfileNotFoundException;
import com.example.PeerTutoringExchange.exception.TutoringOfferNotFoundException;
import com.example.PeerTutoringExchange.model.TutorProfile;
import com.example.PeerTutoringExchange.model.TutoringOffer;
import com.example.PeerTutoringExchange.repository.TutorProfileRepository;
import com.example.PeerTutoringExchange.repository.TutoringOfferRepository;

@Service
@Transactional
public class TutoringOfferService {

    private final TutoringOfferRepository repository;
    private final TutorProfileRepository profileRepository;

    public TutoringOfferService(TutoringOfferRepository repository, TutorProfileRepository profileRepository) {
        this.repository = repository;
        this.profileRepository = profileRepository;
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        requireBody(request);
        TutorProfile owner = getOwnerOrThrow(request.getOwnerId());
        TutoringOffer offer = new TutoringOffer();
        apply(offer, request.getTitle(), request.getDescription(), request.getTags(), owner);
        return toResponse(repository.save(offer));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findAll(int page, int size) {
        return toPage(repository.findAll(pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        requireBody(request);
        TutoringOffer offer = getOrThrow(id);
        TutorProfile owner = getOwnerOrThrow(request.getOwnerId());
        apply(offer, request.getTitle(), request.getDescription(), request.getTags(), owner);
        return toResponse(repository.save(offer));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        requireBody(request);
        Map<String, String> nulls = new LinkedHashMap<>();
        if (request.hasTitle() && request.getTitle() == null) nulls.put("title", "must not be null");
        if (request.hasDescription() && request.getDescription() == null) nulls.put("description", "must not be null");
        if (request.hasTags() && request.getTags() == null) nulls.put("tags", "must not be null");
        if (request.hasOwnerId() && request.getOwnerId() == null) nulls.put("ownerId", "must not be null");
        if (!nulls.isEmpty()) {
            throw new InvalidRequestException("Required fields must not be null", nulls);
        }

        TutoringOffer offer = getOrThrow(id);
        if (request.hasOwnerId()) offer.setOwner(getOwnerOrThrow(request.getOwnerId()));
        if (request.hasTitle()) offer.setTitle(request.getTitle().trim());
        if (request.hasDescription()) offer.setDescription(request.getDescription().trim());
        if (request.hasTags()) setTags(offer, request.getTags());
        return toResponse(repository.save(offer));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse searchByTag(String tag, int page, int size) {
        if (tag == null || tag.isBlank()) {
            throw new InvalidRequestException("tag must not be blank");
        }
        return toPage(repository.findDistinctByTag(tag.trim(), pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findByOwnerId(Long ownerId, int page, int size) {
        getOwnerOrThrow(ownerId);
        return toPage(repository.findByOwner_Id(ownerId, pageable(page, size)));
    }

    // ---- helpers ----

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "offerId"));
    }

    private void requireBody(Object request) {
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
    }

    private TutoringOffer getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TutoringOfferNotFoundException("Tutoring offer not found with id " + id));
    }

    private TutorProfile getOwnerOrThrow(Long ownerId) {
        return profileRepository.findById(ownerId).orElseThrow(
                () -> new TutorProfileNotFoundException("Tutor profile (owner) not found with id " + ownerId));
    }

    private void apply(TutoringOffer offer, String title, String description, List<String> tags, TutorProfile owner) {
        offer.setTitle(title.trim());
        offer.setDescription(description.trim());
        offer.setOwner(owner);
        setTags(offer, tags);
    }

    private void setTags(TutoringOffer offer, List<String> tags) {
        List<String> cleaned = new ArrayList<>();
        for (String tag : tags) {
            cleaned.add(tag.trim());
        }
        offer.getTags().clear();
        offer.getTags().addAll(cleaned);
    }

    private TutoringOfferResponse toResponse(TutoringOffer o) {
        return new TutoringOfferResponse(o.getOfferId(), o.getTitle(), o.getDescription(),
                new ArrayList<>(o.getTags()), o.getOwner().getTutorId());
    }

    private TutoringOfferPageResponse toPage(Page<TutoringOffer> page) {
        return new TutoringOfferPageResponse(page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),
                page.isFirst(), page.isLast());
    }
}
