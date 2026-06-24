package com.marketscope.watchlist;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "watchlists")
public class Watchlist {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID ownerId;

    @Column(nullable = false)
    private String name;

    @ElementCollection
    @CollectionTable(name = "watchlist_symbols", joinColumns = @JoinColumn(name = "watchlist_id"))
    @Column(name = "symbol")
    private Set<String> symbols = new HashSet<>();

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Watchlist() {
        // JPA
    }

    public Watchlist(UUID ownerId, String name, Set<String> symbols) {
        this.ownerId = ownerId;
        this.name = name;
        this.symbols = new HashSet<>(symbols);
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }

    public Set<String> getSymbols() {
        return symbols;
    }

    /**
     * Replaces the entire watchlist state (name + symbol set) in one atomic in-memory mutation,
     * to be followed by a single save() — see AC-05 and the watchlist-validator skill's
     * validate-then-apply pattern. There is no partial setter for name-only or symbols-only
     * mutation in this class precisely to prevent ad hoc partial updates.
     */
    public void applyResolvedState(String newName, Set<String> newSymbols) {
        this.name = newName;
        this.symbols = new HashSet<>(newSymbols);
        this.updatedAt = Instant.now();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
