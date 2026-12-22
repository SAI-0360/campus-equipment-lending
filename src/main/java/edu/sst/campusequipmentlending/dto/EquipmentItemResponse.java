package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.entity.EquipmentItem;

import java.util.LinkedHashSet;
import java.util.Set;

public class EquipmentItemResponse {

    private Long id;
    private String assetName;
    private String description;
    private Set<String> categories;
    private Long ownerId;
    private String ownerName;

    public EquipmentItemResponse() {
    }

    public static EquipmentItemResponse from(EquipmentItem item) {
        EquipmentItemResponse response = new EquipmentItemResponse();
        response.id = item.getId();
        response.assetName = item.getAssetName();
        response.description = item.getDescription();
        response.categories = item.getCategories() != null
                ? new LinkedHashSet<>(item.getCategories())
                : Set.of();
        response.ownerId = item.getOwner().getId();
        response.ownerName = item.getOwner().getName();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getAssetName() {
        return assetName;
    }

    public String getDescription() {
        return description;
    }

    public Set<String> getCategories() {
        return categories;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }
}
