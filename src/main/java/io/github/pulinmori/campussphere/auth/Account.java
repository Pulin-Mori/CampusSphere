package io.github.pulinmori.campussphere.auth;

import io.github.pulinmori.campussphere.department.entity.Department;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(length = 254, nullable = false, unique = true)
    String email;

    @Column(length = 80, nullable = false)
    String displayName;

    @Column(length = 100)
    String passwordHash;

    String googleSub;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    Department department;

    @ElementCollection
    @CollectionTable(
            name = "account_roles",
            joinColumns = @JoinColumn(name = "account_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(
            name = "role_name",
            length = 32,
            columnDefinition = "varchar(32)"
    )
    Set<Role> roles = new HashSet<>();

    boolean enabled = true;

    long sessionNo;

    @Column(length = 64)
    String refreshHash;

    Instant refreshUntil;

    protected Account() {
    }

    Account(String email, String name) {

        this.email = email;
        this.displayName = name;

        roles.add(Role.STUDENT);
    }

    void revoke() {

        sessionNo++;

        refreshHash = null;

        refreshUntil = null;
    }
}