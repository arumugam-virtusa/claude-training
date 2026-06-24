package com.marketscope.watchlist.repository;

import com.marketscope.watchlist.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WatchlistRepository extends JpaRepository<Watchlist, UUID> {

    List<Watchlist> findAllByOwnerId(UUID ownerId);

    long countByOwnerId(UUID ownerId);
}
