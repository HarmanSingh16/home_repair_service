package edu.sst.homerepairservicehub.dto.repairrequest;

import java.util.Set;

public record RepairRequestResponse(
        Long id,
        String title,
        String description,
        Set<String> tags,
        Long ownerId
) {}
