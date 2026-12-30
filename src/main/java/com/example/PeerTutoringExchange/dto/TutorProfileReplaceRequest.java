package com.example.PeerTutoringExchange.dto;

import java.util.List;

import com.example.PeerTutoringExchange.validation.TrimmedSize;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TutorProfileReplaceRequest {

    @NotNull
    @TrimmedSize(min = 2, max = 100)
    private String name;

    @NotNull
    @Email
    @TrimmedSize(min = 3, max = 254)
    private String email;

    @NotNull
    @TrimmedSize(min = 5, max = 1000)
    private String bio;

    @NotNull
    @Size(max = 10)
    private List<@NotNull @TrimmedSize(min = 1, max = 40) String> tags;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<@NotNull @TrimmedSize(min = 1, max = 40) String> getTags() {
        return tags;
    }

    public void setTags(List<@NotNull @TrimmedSize(min = 1, max = 40) String> tags) {
        this.tags = tags;
    }

}
