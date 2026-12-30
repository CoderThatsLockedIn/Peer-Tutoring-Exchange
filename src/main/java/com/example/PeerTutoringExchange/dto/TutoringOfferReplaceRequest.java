package com.example.PeerTutoringExchange.dto;

import java.util.List;

import com.example.PeerTutoringExchange.validation.TrimmedSize;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class TutoringOfferReplaceRequest {

    @NotNull
    @TrimmedSize(min = 2, max = 100)
    private String title;

    @NotNull
    @TrimmedSize(min = 5, max = 1000)
    private String description;

    @NotNull
    @Size(max = 10)
    private List<@NotNull @TrimmedSize(min = 1, max = 40) String> tags;

    @NotNull
    @Positive
    private Long ownerId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<@NotNull @TrimmedSize(min = 1, max = 40) String> getTags() {
        return tags;
    }

    public void setTags(List<@NotNull @TrimmedSize(min = 1, max = 40) String> tags) {
        this.tags = tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

}
