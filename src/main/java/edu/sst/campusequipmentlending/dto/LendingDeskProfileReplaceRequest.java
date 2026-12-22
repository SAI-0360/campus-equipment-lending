package edu.sst.campusequipmentlending.dto;

import java.util.Set;

public class LendingDeskProfileReplaceRequest {

    private String name;
    private String email;
    private String summary;
    private Set<String> categories;

    public LendingDeskProfileReplaceRequest() {
    }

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

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Set<String> getCategories() {
        return categories;
    }

    public void setCategories(Set<String> categories) {
        this.categories = categories;
    }
}
