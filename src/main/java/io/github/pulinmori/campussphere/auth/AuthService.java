package io.github.pulinmori.campussphere.auth;

import io.github.pulinmori.campussphere.auth.Forms.*;
import io.github.pulinmori.campussphere.common.exception.*;
import io.github.pulinmori.campussphere.department.entity.Department;
import io.github.pulinmori.campussphere.department.repository.DepartmentRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class AuthService {

    private final AccountRepository accounts;
    private final DepartmentRepository departments;
    private final PasswordEncoder passwords;
    private final JwtService jwt;

    private final SecureRandom random = new SecureRandom();

    private final String dummy;

    public AuthService(
            AccountRepository accounts,
            DepartmentRepository departments,
            PasswordEncoder passwords,
            JwtService jwt
    ) {

        this.accounts = accounts;
        this.departments = departments;
        this.passwords = passwords;
        this.jwt = jwt;

        dummy = passwords.encode(
                UUID.randomUUID().toString()
        );
    }

    // Normalize email addresses
    private String normalize(String email) {

        return email.strip().toLowerCase(Locale.ROOT);
    }

    // Retrieve department
    private Department department(Long id) {

        return departments.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found"
                        )
                );
    }

    // Retrieve and lock account
    private Account lock(long id) {

        return accounts.lock(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found"
                        )
                );
    }

    // Register a new student
    public Profile register(Register form) {

        String email = normalize(form.email());

        if (accounts.existsByEmail(email)) {

            throw new DuplicateResourceException(
                    "Email already registered"
            );
        }

        if (form.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Password exceeds 72 bytes"
            );
        }

        Account account = new Account(
                email,
                form.name().strip()
        );

        account.department = department(form.departmentId());

        account.passwordHash = passwords.encode(
                form.password()
        );

        return Profile.of(
                accounts.saveAndFlush(account)
        );
    }

    // Authenticate email and password
    public Tokens login(Login form) {

        Account account = accounts.findByEmail(
                normalize(form.email())
        ).orElse(null);

        String hash = account == null
                ? null
                : account.passwordHash;

        boolean valid =
                form.password()
                        .getBytes(StandardCharsets.UTF_8).length <= 72
                && passwords.matches(
                        form.password(),
                        hash == null ? dummy : hash
                );

        if (!valid || hash == null || !account.enabled) {

            throw new ResponseStatusException(
                    UNAUTHORIZED
            );
        }

        return issue(account);
    }

    // Hash randomly generated refresh tokens
    private String digest(String token) {

        try {

            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest(token.getBytes(
                                    StandardCharsets.UTF_8
                            ))
            );

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(exception);
        }
    }

    // Generate a new refresh token
    private String rotate(Account account, Duration lifetime) {

        account.revoke();

        byte[] bytes = new byte[32];

        random.nextBytes(bytes);

        String raw = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        account.refreshHash = digest(raw);

        account.refreshUntil = Instant.now().plus(lifetime);

        return raw;
    }

    // Generate access and refresh tokens
    private Tokens issue(Account account) {

        String refresh = rotate(
                account,
                Duration.ofDays(7)
        );

        return new Tokens(
                jwt.issue(account),
                refresh,
                JwtService.TTL
        );
    }

    // Refresh authentication session
    public Tokens refresh(Refresh form) {

        Account account = accounts.findByRefreshHash(
                digest(form.refreshToken())
        ).orElseThrow(() ->
                new ResponseStatusException(UNAUTHORIZED)
        );

        if (!account.enabled
                || account.refreshUntil == null
                || !account.refreshUntil.isAfter(Instant.now())) {

            throw new ResponseStatusException(
                    UNAUTHORIZED
            );
        }

        return issue(account);
    }

    // Logout
    public void logout(long id) {

        lock(id).revoke();
    }

    // Retrieve current profile
    @Transactional(readOnly = true)
    public Profile me(long id) {

        return Profile.of(
                accounts.findById(id).orElseThrow()
        );
    }

    // Update current profile
    public Profile edit(long id, Edit form) {

        Account account = lock(id);

        account.displayName = form.name().strip();

        account.department = department(
                form.departmentId()
        );

        return Profile.of(account);
    }

    // Administrator role and account management
    public Profile changeAccess(
            long caller,
            long target,
            Access form
    ) {

        if (caller == target) {

            throw new ResponseStatusException(FORBIDDEN);
        }

        Account account = lock(target);

        account.roles.clear();

        account.roles.addAll(form.roles());

        account.enabled = form.enabled();

        account.revoke();

        return Profile.of(account);
    }

    // Google OpenID Connect login
    public String google(OidcUser identity) {

        if (!Boolean.TRUE.equals(identity.getEmailVerified())
                || identity.getEmail() == null) {

            throw new ResponseStatusException(FORBIDDEN);
        }

        Account account = accounts.findByGoogleSub(
                identity.getSubject()
        ).orElseGet(() -> {

            String email = normalize(identity.getEmail());

            if (accounts.existsByEmail(email)) {

                throw new DuplicateResourceException(
                        "Use the original login method"
                );
            }

            Account student = new Account(email, "Student");

            student.googleSub = identity.getSubject();

            return accounts.saveAndFlush(student);
        });

        if (!account.enabled) {

            throw new ResponseStatusException(FORBIDDEN);
        }

        return rotate(
                account,
                Duration.ofSeconds(90)
        );
    }
}