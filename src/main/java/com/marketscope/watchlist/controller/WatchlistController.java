package com.marketscope.watchlist.controller;

import com.marketscope.watchlist.Watchlist;
import com.marketscope.watchlist.dto.WatchlistDtos.*;
import com.marketscope.watchlist.service.WatchlistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * specs/watchlist_spec.md AC-04, AC-05. CUSTOMER-only — watchlists are a customer-owned resource.
 */
@RestController
@RequestMapping("/api/watchlists")
@PreAuthorize("hasRole('CUSTOMER')")
public class WatchlistController {

    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<WatchlistResponse> list(Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        return watchlistService.listOwnedBy(ownerId).stream().map(WatchlistResponse::from).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<WatchlistResponse> create(
            @Valid @RequestBody CreateWatchlistRequest request, Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        Watchlist watchlist = watchlistService.create(ownerId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(WatchlistResponse.from(watchlist));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public WatchlistResponse update(
            @PathVariable UUID id,
            @RequestBody UpdateWatchlistRequest request,
            Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        Watchlist watchlist = watchlistService.update(ownerId, id, request);
        return WatchlistResponse.from(watchlist);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> delete(@PathVariable UUID id, Authentication authentication) {
        UUID ownerId = UUID.fromString(authentication.getName());
        watchlistService.delete(ownerId, id);
        return ResponseEntity.noContent().build();
    }
}
