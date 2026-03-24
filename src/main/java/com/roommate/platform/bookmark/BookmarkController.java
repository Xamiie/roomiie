package com.roommate.platform.bookmark;

import com.roommate.platform.user.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;

    @PostMapping("/{listingId}")
    public ResponseEntity<Bookmark> addBookmark(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            @PathVariable UUID listingId) {
        Bookmark bookmark = bookmarkService.addBookmark(userDetails.getId(), listingId);
        return ResponseEntity.status(HttpStatus.CREATED).body(bookmark);
    }

    @DeleteMapping("/{listingId}")
    public ResponseEntity<Void> removeBookmark(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            @PathVariable UUID listingId) {
        bookmarkService.removeBookmark(userDetails.getId(), listingId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<Bookmark>> getUserBookmarks(
            @AuthenticationPrincipal CustomUserDetailsService.CustomUserDetails userDetails,
            Pageable pageable) {
        return ResponseEntity.ok(bookmarkService.getUserBookmarks(userDetails.getId(), pageable));
    }
}
