package edu.sst.homerepairservicehub.entity;

import jakarta.persistence.*;
import java.util.Set;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = CustomerProfile.EMAIL_UNIQUE_CONSTRAINT, columnNames = "email"))
public class CustomerProfile {
    // Keep the constraint name already used by the Lab 02 PostgreSQL schema.
    public static final String EMAIL_UNIQUE_CONSTRAINT = "uk9bl1a1xca9kdpxwb73y15nx6s";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false, length = 2000)
    private String description;

    @ElementCollection
    @Column(name = "tag", nullable = false)
    private Set<String> tags;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }
}
