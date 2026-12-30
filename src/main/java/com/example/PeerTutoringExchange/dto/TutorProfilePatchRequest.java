package com.example.PeerTutoringExchange.dto;

import java.util.List;

import com.example.PeerTutoringExchange.validation.TrimmedSize;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Omitted fields stay unchanged; the has*() flags tell an omitted field from an explicit null. */
public class TutorProfilePatchRequest {

    @TrimmedSize(min = 2, max = 100)
    private String name;
    private boolean namePresent;

    @Email
    @TrimmedSize(min = 3, max = 254)
    private String email;
    private boolean emailPresent;

    @TrimmedSize(min = 5, max = 1000)
    private String bio;
    private boolean bioPresent;

    @Size(max = 10)
    private List<@NotNull @TrimmedSize(min = 1, max = 40) String> tags;
    private boolean tagsPresent;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.namePresent = true;
    }

    public boolean hasName() {
        return namePresent;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailPresent = true;
    }

    public boolean hasEmail() {
        return emailPresent;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioPresent = true;
    }

    public boolean hasBio() {
        return bioPresent;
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

}
