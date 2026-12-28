package edu.sst.homerepairservicehub.dto.customerprofile;

import jakarta.validation.constraints.*;
import java.util.Set;

public record CustomerProfilePatchRequest(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String name,
        @Pattern(regexp = "(?s).*\\S.*") @Email @Size(max = 255) String email,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 2000) String description,
        @Size(min = 1) Set<@NotBlank @Size(max = 255) String> tags
) {}
