package com.roommate.platform.bookmark;

import com.roommate.platform.subscription.RequiresFeature;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;

    @Transactional
    @RequiresFeature("FAVORITES") // Enforcing Basic Premium or higher
    public Bookmark addBookmark(UUID userId, UUID listingId) {
        if (bookmarkRepository.existsByUserIdAndListingId(userId, listingId)) {
            throw new IllegalStateException("Listing already bookmarked");
        }

        Bookmark bookmark = Bookmark.builder()
                .userId(userId)
                .listingId(listingId)
                .build();

        return bookmarkRepository.save(bookmark);
    }

    @Transactional
    public void removeBookmark(UUID userId, UUID listingId) {
        bookmarkRepository.findByUserIdAndListingId(userId, listingId)
                .ifPresent(bookmarkRepository::delete);
    }

    @Transactional(readOnly = true)
    public Page<Bookmark> getUserBookmarks(UUID userId, Pageable pageable) {
        return bookmarkRepository.findByUserId(userId, pageable);
    }
}
