package edu.sst.homerepairservicehub.dto.repairrequest;

import jakarta.validation.constraints.*;
import java.util.Set;

public record RepairRequestPatchRequest(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String title,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 2000) String description,
        @Size(min = 1) Set<@NotBlank @Size(max = 255) String> tags,
        @Positive Long ownerId
) {}
