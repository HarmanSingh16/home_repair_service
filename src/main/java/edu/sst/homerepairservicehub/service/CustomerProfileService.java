package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.customerprofile.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.customerprofile.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.customerprofile.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.customerprofile.CustomerProfileResponse;

import java.util.List;

public interface CustomerProfileService {
    CustomerProfileResponse create(CustomerProfileCreateRequest request);

    List<CustomerProfileResponse> findAll();

    CustomerProfileResponse findById(Long id);

    CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request);

    CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request);

    List<CustomerProfileResponse> searchByTag(String tag);
}
