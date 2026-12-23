package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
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
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository profileRepository;

    public LendingDeskProfileService(LendingDeskProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        if (request == null || isBlank(request.getName()) || isBlank(request.getEmail()) || isBlank(request.getSummary())) {
            throw new IllegalArgumentException("name, email, and summary are required");
        }

        String email = normalizeAndValidateEmail(request.getEmail());
        checkEmailConflict(email, null);

        LendingDeskProfile profile = new LendingDeskProfile();
        profile.setName(request.getName().trim());
        profile.setEmail(email);
        profile.setSummary(request.getSummary().trim());
        profile.setCategories(cleanCategories(request.getCategories()));

        LendingDeskProfile saved = profileRepository.save(profile);
        return LendingDeskProfileResponse.from(saved);
    }

    public List<LendingDeskProfileResponse> findAll() {
        return profileRepository.findAll().stream()
                .map(LendingDeskProfileResponse::from)
                .collect(Collectors.toList());
    }

    public LendingDeskProfileResponse findById(Long id) {
        return LendingDeskProfileResponse.from(findEntityOrThrow(id));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile existing = findEntityOrThrow(id);

        if (request == null || isBlank(request.getName()) || isBlank(request.getEmail()) || isBlank(request.getSummary())) {
            throw new IllegalArgumentException("name, email, and summary are required");
        }

        String email = normalizeAndValidateEmail(request.getEmail());
        checkEmailConflict(email, id);

        existing.setName(request.getName().trim());
        existing.setEmail(email);
        existing.setSummary(request.getSummary().trim());
        existing.setCategories(cleanCategories(request.getCategories()));

        LendingDeskProfile saved = profileRepository.save(existing);
        return LendingDeskProfileResponse.from(saved);
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile existing = findEntityOrThrow(id);

        if (request != null) {
            if (request.getName() != null) {
                if (request.getName().isBlank()) {
                    throw new IllegalArgumentException("name cannot be blank");
                }
                existing.setName(request.getName().trim());
            }
            if (request.getEmail() != null) {
                String email = normalizeAndValidateEmail(request.getEmail());
                checkEmailConflict(email, id);
                existing.setEmail(email);
            }
            if (request.getSummary() != null) {
                if (request.getSummary().isBlank()) {
                    throw new IllegalArgumentException("summary cannot be blank");
                }
                existing.setSummary(request.getSummary().trim());
            }
            if (request.getCategories() != null) {
                existing.setCategories(cleanCategories(request.getCategories()));
            }
        }

        LendingDeskProfile saved = profileRepository.save(existing);
        return LendingDeskProfileResponse.from(saved);
    }

    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        if (isBlank(tag)) {
            throw new IllegalArgumentException("tag query parameter is required");
        }
        return profileRepository.findDistinctByTag(tag.trim()).stream()
                .map(LendingDeskProfileResponse::from)
                .collect(Collectors.toList());
    }

    private LendingDeskProfile findEntityOrThrow(Long id) {
        Optional<LendingDeskProfile> profile = profileRepository.findById(id);
        if (profile.isPresent()) {
            return profile.get();
        }
        throw new EntityNotFoundException("LendingDeskProfile not found with id: " + id);
    }

    private void checkEmailConflict(String email, Long currentId) {
        Optional<LendingDeskProfile> existing = profileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentId)) {
            throw new IllegalStateException("Contact email already in use: " + email);
        }
    }

    private String normalizeAndValidateEmail(String rawEmail) {
        String email = rawEmail.trim();
        if (email.isEmpty() || !email.contains("@") || email.startsWith("@") || email.endsWith("@")) {
            throw new IllegalArgumentException("email must be a valid email address");
        }
        return email;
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
