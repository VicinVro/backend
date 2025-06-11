package io.backend.demo.controller.follow;

import io.backend.demo.service.follow.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/follow")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;

    @PostMapping("/{followerId}/follow/{followingId}")
    public ResponseEntity<?> followUser(@PathVariable UUID followerId, @PathVariable UUID followingId) {
        followService.follow(followerId, followingId);
        return ResponseEntity.ok("Followed successfully");
    }

    @DeleteMapping("/{followerId}/unfollow/{followingId}")
    public ResponseEntity<?> unfollowUser(@PathVariable UUID followerId, @PathVariable UUID followingId) {
        followService.unfollow(followerId, followingId);
        return ResponseEntity.ok("Unfollowed successfully");
    }

    @GetMapping("/{followerId}/is-following/{followingId}")
    public ResponseEntity<?> isFollowing(@PathVariable UUID followerId, @PathVariable UUID followingId) {
        boolean following = followService.isFollowing(followerId, followingId);
        return ResponseEntity.ok(following);
    }
}
