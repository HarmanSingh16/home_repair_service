package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.*;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.exception.CustomerProfileNotFoundException;
import edu.sst.homerepairservicehub.exception.RepairRequestNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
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

    public RepairRequestPageResponse findAll(int page, int size) {
        return toPageResponse(PagedQuery.read(page, size, listings::findAll));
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

    public RepairRequestPageResponse searchByTag(String tag, int page, int size) {
        return toPageResponse(PagedQuery.read(page, size, pageable -> listings.findDistinctByTag(tag, pageable)));
    }

    public RepairRequestPageResponse findByOwnerId(Long ownerId, int page, int size) {
        requireCustomerProfile(ownerId);
        return toPageResponse(PagedQuery.read(page, size, pageable -> listings.findByOwner_Id(ownerId, pageable)));
    }

    private RepairRequest requireRepairRequest(Long id) {
        return listings.findById(id).orElseThrow(() -> new RepairRequestNotFoundException(id));
    }

    private CustomerProfile requireCustomerProfile(Long id) {
        return profiles.findById(id).orElseThrow(() -> new CustomerProfileNotFoundException(id));
    }

    private RepairRequestResponse save(RepairRequest listing, String title, String description,
                                       List<String> tags, Long ownerId) {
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
            listing.setTags(new HashSet<>(tags));
        }
        return toResponse(listings.save(listing));
    }

    private RepairRequestPageResponse toPageResponse(Page<RepairRequest> result) {
        return new RepairRequestPageResponse(result.map(this::toResponse).getContent(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(),
                result.getTotalElements() == 0 || result.isFirst(), result.getNumber() >= result.getTotalPages() - 1);
    }

    private RepairRequestResponse toResponse(RepairRequest listing) {
        return new RepairRequestResponse(listing.getId(), listing.getTitle(), listing.getDescription(),
                Set.copyOf(listing.getTags()), listing.getOwner().getId());
    }
}
