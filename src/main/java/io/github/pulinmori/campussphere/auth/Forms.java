package io.github.pulinmori.campussphere.auth;

import jakarta.validation.constraints.*;

import java.util.Set;

public final class Forms {

    private Forms() {
    }

    public record Register(

            @NotBlank
            @Size(max = 80)
            String name,

            @NotBlank
            @Email
            @Size(max = 254)
            String email,

            @NotBlank
            @Size(min = 15, max = 72)
            String password,

            @NotNull
            @Positive
            Long departmentId

    ) {
    }

    public record Login(

            @NotBlank
            @Email
            @Size(max = 254)
            String email,

            @NotBlank
            @Size(max = 72)
            String password

    ) {
    }

    public record Refresh(

            @NotBlank
            @Size(max = 100)
            String refreshToken

    ) {
    }

    public record Tokens(

            String accessToken,

            String refreshToken,

            int expiresIn

    ) {
    }

    public record Edit(

            @NotBlank
            @Size(max = 80)
            String name,

            @NotNull
            @Positive
            Long departmentId

    ) {
    }

    public record Access(

            @NotEmpty
            Set<@NotNull Role> roles,

            @NotNull
            Boolean enabled

    ) {
    }

    public record Profile(

            Long id,

            String name,

            String email,

            Long departmentId,

            Set<Role> roles,

            boolean enabled

    ) {

        static Profile of(Account account) {

            return new Profile(
                    account.id,
                    account.displayName,
                    account.email,
                    account.department == null
                            ? null
                            : account.department.getId(),
                    Set.copyOf(account.roles),
                    account.enabled
            );
        }
    }
}