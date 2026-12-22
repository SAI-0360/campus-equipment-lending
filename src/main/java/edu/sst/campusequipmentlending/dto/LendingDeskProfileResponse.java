package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;

import java.util.LinkedHashSet;
import java.util.Set;

public class LendingDeskProfileResponse {

    private Long id;
    private String name;
    private String email;
    private String summary;
    private Set<String> categories;

    public LendingDeskProfileResponse() {
    }

    public static LendingDeskProfileResponse from(LendingDeskProfile profile) {
        LendingDeskProfileResponse response = new LendingDeskProfileResponse();
        response.id = profile.getId();
        response.name = profile.getName();
        response.email = profile.getEmail();
        response.summary = profile.getSummary();
        response.categories = profile.getCategories() != null
                ? new LinkedHashSet<>(profile.getCategories())
                : Set.of();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getSummary() {
        return summary;
    }

    public Set<String> getCategories() {
        return categories;
    }
}
