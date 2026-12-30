package com.example.PeerTutoringExchange.dto;

import java.util.List;

import com.example.PeerTutoringExchange.validation.TrimmedSize;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Omitted fields stay unchanged; the has*() flags tell an omitted field from an explicit null. */
public class TutoringOfferPatchRequest {

    @TrimmedSize(min = 2, max = 100)
    private String title;
    private boolean titlePresent;

    @TrimmedSize(min = 5, max = 1000)
    private String description;
    private boolean descriptionPresent;

    @Size(max = 10)
    private List<@NotNull @TrimmedSize(min = 1, max = 40) String> tags;
    private boolean tagsPresent;

    @Positive
    private Long ownerId;
    private boolean ownerIdPresent;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titlePresent = true;
    }

    public boolean hasTitle() {
        return titlePresent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    public boolean hasDescription() {
        return descriptionPresent;
    }

    public List<@NotNull @TrimmedSize(min = 1, max = 40) String> getTags() {
        return tags;
    }

    public void setTags(List<@NotNull @TrimmedSize(min = 1, max = 40) String> tags) {
        this.tags = tags;
        this.tagsPresent = true;
    }

    public boolean hasTags() {
        return tagsPresent;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdPresent = true;
    }

    public boolean hasOwnerId() {
        return ownerIdPresent;
    }

}
