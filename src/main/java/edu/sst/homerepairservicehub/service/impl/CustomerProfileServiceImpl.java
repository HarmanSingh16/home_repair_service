package edu.sst.homerepairservicehub.service.impl;

import edu.sst.homerepairservicehub.dto.customerprofile.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.customerprofile.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.customerprofile.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.customerprofile.CustomerProfileResponse;
import edu.sst.homerepairservicehub.model.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.service.CustomerProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class CustomerProfileServiceImpl implements CustomerProfileService {
    private final CustomerProfileRepository profiles;

    public CustomerProfileServiceImpl(CustomerProfileRepository profiles) {
        this.profiles = profiles;
    }

    @Transactional
    @Override
    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        return save(new CustomerProfile(), request.name(), request.email(), request.description(), request.tags());
    }

    @Override
    public List<CustomerProfileResponse> findAll() {
        return profiles.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public CustomerProfileResponse findById(Long id) {
        return toResponse(requireCustomerProfile(id));
    }

    @Transactional
    @Override
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        return save(requireCustomerProfile(id), request.name(), request.email(), request.description(), request.tags());
    }

    @Transactional
    @Override
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        return save(requireCustomerProfile(id), request.name(), request.email(), request.description(), request.tags());
    }

    @Override
    public List<CustomerProfileResponse> searchByTag(String tag) {
        return profiles.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    private CustomerProfile requireCustomerProfile(Long id) {
        return profiles.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private CustomerProfileResponse save(CustomerProfile profile, String name, String email,
                                         String description, Set<String> tags) {
        if (email != null) {
            profiles.findByEmailIgnoreCase(email)
                    .filter(other -> !other.getId().equals(profile.getId()))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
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
            profile.setTags(tags);
        }
        return toResponse(profiles.save(profile));
    }

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getDescription(), Set.copyOf(profile.getTags()));
    }
}
