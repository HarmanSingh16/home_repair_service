package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.*;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class RepairRequestService {
    private final CustomerProfileRepository profiles;
    private final RepairRequestRepository listings;

    public RepairRequestService(CustomerProfileRepository profiles, RepairRequestRepository listings) {
        this.profiles = profiles;
        this.listings = listings;
    }

    @Transactional
    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        return save(new RepairRequest(), request.title(), request.description(), request.tags(), request.ownerId());
    }

    public List<RepairRequestResponse> findAll() {
        return listings.findAll().stream().map(this::toResponse).toList();
    }

    public RepairRequestResponse findById(Long id) {
        return toResponse(requireRepairRequest(id));
    }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        return save(requireRepairRequest(id), request.title(), request.description(), request.tags(), request.ownerId());
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        return save(requireRepairRequest(id), request.title(), request.description(), request.tags(), request.ownerId());
    }

    public List<RepairRequestResponse> searchByTag(String tag) {
        return listings.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        requireCustomerProfile(ownerId);
        return listings.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private RepairRequest requireRepairRequest(Long id) {
        return listings.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private CustomerProfile requireCustomerProfile(Long id) {
        return profiles.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private RepairRequestResponse save(RepairRequest listing, String title, String description,
                                       Set<String> tags, Long ownerId) {
        if (ownerId != null) {
            listing.setOwner(requireCustomerProfile(ownerId));
        }
        if (title != null) {
            listing.setTitle(title);
        }
        if (description != null) {
            listing.setDescription(description);
        }
        if (tags != null) {
            listing.setTags(tags);
        }
        return toResponse(listings.save(listing));
    }

    private RepairRequestResponse toResponse(RepairRequest listing) {
        return new RepairRequestResponse(listing.getId(), listing.getTitle(), listing.getDescription(),
                Set.copyOf(listing.getTags()), listing.getOwner().getId());
    }
}
