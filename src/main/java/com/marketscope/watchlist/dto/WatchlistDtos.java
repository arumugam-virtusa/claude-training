package com.marketscope.watchlist.dto;

import com.marketscope.watchlist.Watchlist;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public class WatchlistDtos {

    public record CreateWatchlistRequest(
            @NotBlank String name,
            @NotEmpty Set<String> symbols
    ) {
    }

    /**
     * All fields optional/nullable individually, but applied atomically as a single resolved
     * target state — see AC-05 and .claude/skills/watchlist-validator/SKILL.md.
     */
    public record UpdateWatchlistRequest(
            String newName,
            Set<String> addSymbols,
            Set<String> removeSymbols
    ) {
    }

    public record WatchlistResponse(
            UUID id,
            String name,
            Set<String> symbols,
            Instant createdAt,
            Instant updatedAt
    ) {
        public static WatchlistResponse from(Watchlist watchlist) {
            return new WatchlistResponse(
                    watchlist.getId(), watchlist.getName(), watchlist.getSymbols(),
                    watchlist.getCreatedAt(), watchlist.getUpdatedAt());
        }
    }
}
