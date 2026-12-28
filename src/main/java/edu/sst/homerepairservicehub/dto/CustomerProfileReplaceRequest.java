package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record CustomerProfileReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(min = 1, max = 254) String email,
        @NotBlank @Size(min = 5, max = 1000) String description,
        @NotNull @Size(max = 10) List<@NotBlank @Size(min = 1, max = 40) String> tags
) {
    public CustomerProfileReplaceRequest {
        name = RequestText.trim(name);
        description = RequestText.trim(description);
        tags = RequestText.trimTags(tags);
    }
}
