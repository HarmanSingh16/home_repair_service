package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.repairrequest.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.repairrequest.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.repairrequest.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.repairrequest.RepairRequestResponse;

import java.util.List;

public interface RepairRequestService {
    RepairRequestResponse create(RepairRequestCreateRequest request);

    List<RepairRequestResponse> findAll();

    RepairRequestResponse findById(Long id);

    RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request);

    RepairRequestResponse patch(Long id, RepairRequestPatchRequest request);

    List<RepairRequestResponse> searchByTag(String tag);

    List<RepairRequestResponse> findByOwnerId(Long ownerId);
}
