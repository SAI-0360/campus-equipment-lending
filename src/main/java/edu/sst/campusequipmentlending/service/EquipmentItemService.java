package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class EquipmentItemService {

    private final EquipmentItemRepository itemRepository;
    private final LendingDeskProfileRepository profileRepository;

    public EquipmentItemService(
            EquipmentItemRepository itemRepository,
            LendingDeskProfileRepository profileRepository) {
        this.itemRepository = itemRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        if (request == null || isBlank(request.getAssetName())
                || isBlank(request.getDescription()) || request.getOwnerId() == null) {
            throw new IllegalArgumentException("assetName, description, and ownerId are required");
        }

        LendingDeskProfile owner = findOwnerOrThrow(request.getOwnerId());

        EquipmentItem item = new EquipmentItem();
        item.setAssetName(request.getAssetName().trim());
        item.setDescription(request.getDescription().trim());
        item.setCategories(cleanCategories(request.getCategories()));
        item.setOwner(owner);

        EquipmentItem saved = itemRepository.save(item);
        return EquipmentItemResponse.from(saved);
    }

    public List<EquipmentItemResponse> findAll() {
        return itemRepository.findAll().stream()
                .map(EquipmentItemResponse::from)
                .collect(Collectors.toList());
    }

    public EquipmentItemResponse findById(Long id) {
        return EquipmentItemResponse.from(findEntityOrThrow(id));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem existing = findEntityOrThrow(id);

        if (request == null || isBlank(request.getAssetName())
                || isBlank(request.getDescription()) || request.getOwnerId() == null) {
            throw new IllegalArgumentException("assetName, description, and ownerId are required");
        }

        LendingDeskProfile owner = findOwnerOrThrow(request.getOwnerId());

        existing.setAssetName(request.getAssetName().trim());
        existing.setDescription(request.getDescription().trim());
        existing.setCategories(cleanCategories(request.getCategories()));
        existing.setOwner(owner);

        EquipmentItem saved = itemRepository.save(existing);
        return EquipmentItemResponse.from(saved);
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem existing = findEntityOrThrow(id);

        if (request != null) {
            if (request.getAssetName() != null) {
                if (request.getAssetName().isBlank()) {
                    throw new IllegalArgumentException("assetName cannot be blank");
                }
                existing.setAssetName(request.getAssetName().trim());
            }
            if (request.getDescription() != null) {
                if (request.getDescription().isBlank()) {
                    throw new IllegalArgumentException("description cannot be blank");
                }
                existing.setDescription(request.getDescription().trim());
            }
            if (request.getCategories() != null) {
                existing.setCategories(cleanCategories(request.getCategories()));
            }
            if (request.getOwnerId() != null) {
                existing.setOwner(findOwnerOrThrow(request.getOwnerId()));
            }
        }

        EquipmentItem saved = itemRepository.save(existing);
        return EquipmentItemResponse.from(saved);
    }

    public List<EquipmentItemResponse> searchByTag(String tag) {
        if (isBlank(tag)) {
            throw new IllegalArgumentException("tag query parameter is required");
        }
        return itemRepository.findDistinctByTag(tag.trim()).stream()
                .map(EquipmentItemResponse::from)
                .collect(Collectors.toList());
    }

    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new EntityNotFoundException("LendingDeskProfile not found with id: " + ownerId);
        }
        return itemRepository.findByOwner_Id(ownerId).stream()
                .map(EquipmentItemResponse::from)
                .collect(Collectors.toList());
    }

    private EquipmentItem findEntityOrThrow(Long id) {
        Optional<EquipmentItem> item = itemRepository.findById(id);
        if (item.isPresent()) {
            return item.get();
        }
        throw new EntityNotFoundException("EquipmentItem not found with id: " + id);
    }

    private LendingDeskProfile findOwnerOrThrow(Long ownerId) {
        Optional<LendingDeskProfile> owner = profileRepository.findById(ownerId);
        if (owner.isPresent()) {
            return owner.get();
        }
        throw new EntityNotFoundException("LendingDeskProfile not found with id: " + ownerId);
    }

    private Set<String> cleanCategories(Set<String> categories) {
        if (categories == null) {
            return new LinkedHashSet<>();
        }
        Set<String> cleaned = new LinkedHashSet<>();
        for (String category : categories) {
            if (isBlank(category)) {
                throw new IllegalArgumentException("category tags cannot be blank");
            }
            cleaned.add(category.trim());
        }
        return cleaned;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
