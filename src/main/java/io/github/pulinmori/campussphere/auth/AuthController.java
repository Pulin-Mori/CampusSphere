package io.github.pulinmori.campussphere.auth;

import io.github.pulinmori.campussphere.auth.Forms.*;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Profile register(
            @Valid @RequestBody Register form
    ) {

        return service.register(form);
    }

    @PostMapping("/auth/login")
    public Tokens login(
            @Valid @RequestBody Login form
    ) {

        return service.login(form);
    }

    @PostMapping("/auth/refresh")
    public Tokens refresh(
            @Valid @RequestBody Refresh form
    ) {

        return service.refresh(form);
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(Authentication auth) {

        service.logout(
                Long.parseLong(auth.getName())
        );
    }

    @GetMapping("/me")
    public Profile me(Authentication auth) {

        return service.me(
                Long.parseLong(auth.getName())
        );
    }

    @PutMapping("/me")
    public Profile edit(
            Authentication auth,
            @Valid @RequestBody Edit form
    ) {

        return service.edit(
                Long.parseLong(auth.getName()),
                form
        );
    }

    @PutMapping("/admin/users/{id}/access")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Profile changeAccess(
            Authentication auth,
            @PathVariable("id") long id,
            @Valid @RequestBody Access form
    ) {

        return service.changeAccess(
                Long.parseLong(auth.getName()),
                id,
                form
        );
    }
}