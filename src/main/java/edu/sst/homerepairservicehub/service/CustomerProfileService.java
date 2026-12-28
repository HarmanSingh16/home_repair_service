package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.*;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.exception.CustomerProfileNotFoundException;
import edu.sst.homerepairservicehub.exception.DuplicateCustomerProfileEmailException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class CustomerProfileService {
    private final CustomerProfileRepository profiles;

    public CustomerProfileService(CustomerProfileRepository profiles) {
        this.profiles = profiles;
    }

    @Transactional
    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        return save(new CustomerProfile(), request.name(), request.email(), request.description(), request.tags());
    }

    public CustomerProfilePageResponse findAll(int page, int size) {
        return toPageResponse(PagedQuery.read(page, size, profiles::findAll));
    }

    public CustomerProfileResponse findById(Long id) {
        return toResponse(requireCustomerProfile(id));
    }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        return save(requireCustomerProfile(id), request.name(), request.email(), request.description(), request.tags());
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        return save(requireCustomerProfile(id), request.name(), request.email(), request.description(), request.tags());
    }

    public CustomerProfilePageResponse searchByTag(String tag, int page, int size) {
        return toPageResponse(PagedQuery.read(page, size, pageable -> profiles.findDistinctByTag(tag, pageable)));
    }

    private CustomerProfile requireCustomerProfile(Long id) {
        return profiles.findById(id).orElseThrow(() -> new CustomerProfileNotFoundException(id));
    }

    private CustomerProfileResponse save(CustomerProfile profile, String name, String email,
                                         String description, List<String> tags) {
        if (email != null) {
            profiles.findByEmailIgnoreCase(email)
                    .filter(other -> !other.getId().equals(profile.getId()))
                    .ifPresent(other -> {
                        throw new DuplicateCustomerProfileEmailException();
                    });
            profile.setEmail(email.toLowerCase(Locale.ROOT));
        }
        if (name != null) {
            profile.setName(name);
        }
        if (description != null) {
            profile.setDescription(description);
        }
        if (tags != null) {
            profile.setTags(new HashSet<>(tags));
        }
        try {
            return toResponse(profiles.saveAndFlush(profile));
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException constraint
                    && "23505".equals(constraint.getSQLState())
                    && CustomerProfile.EMAIL_UNIQUE_CONSTRAINT.equals(constraint.getConstraintName())) {
                throw new DuplicateCustomerProfileEmailException();
            }
            throw exception;
        }
    }

    private CustomerProfilePageResponse toPageResponse(Page<CustomerProfile> result) {
        return new CustomerProfilePageResponse(result.map(this::toResponse).getContent(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(),
                result.getTotalElements() == 0 || result.isFirst(), result.getNumber() >= result.getTotalPages() - 1);
    }

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getDescription(), Set.copyOf(profile.getTags()));
    }
}
