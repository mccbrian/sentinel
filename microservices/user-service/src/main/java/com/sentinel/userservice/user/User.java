package com.sentinel.userservice.user;

import com.sentinel.userservice.common.exception.InvalidUserStatusTransitionException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
public class User {

    @Id
    private UUID id;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected User() {
    }

    private User(
            UUID id,
            String email,
            String firstName,
            String lastName,
            UserStatus status,
            Instant createdAt,
            Instant updatedAt) {

        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static User create(
            String email,
            String firstName,
            String lastName) {

        Instant now = Instant.now();

        return new User(
                UUID.randomUUID(),
                email.trim().toLowerCase(Locale.ROOT),
                firstName.trim(),
                lastName.trim(),
                UserStatus.ACTIVE,
                now,
                now
        );
    }

    public void changeStatus(UserStatus newStatus) {
        if (status == UserStatus.CLOSED
                && newStatus != UserStatus.CLOSED) {

            throw new InvalidUserStatusTransitionException(
                    "A closed user cannot transition to another status."
            );
        }

        if (status == newStatus) {
            return;
        }

        this.status = newStatus;
        this.updatedAt = Instant.now();
    }
}