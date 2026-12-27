package io.github.pulinmori.campussphere.department.dto;

import java.util.Locale;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(

        @NotBlank(message = "Department code is required")
        @Pattern(
                regexp = "^[A-Z][A-Z0-9]{1,11}$",
                message = "Code must contain 2 to 12 uppercase letters or digits and start with a letter"
        )
        String code,

        @NotBlank(message = "Department name is required")
        @Size(
                max = 100,
                message = "Department name cannot exceed 100 characters"
        )
        String name

) {

    public DepartmentRequest {

        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }

        if (name != null) {
            name = name.strip();
        }
    }
}