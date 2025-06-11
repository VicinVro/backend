package io.backend.demo.service.follow;

import io.backend.demo.db.follow.Follow;
import io.backend.demo.repository.follow.FollowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FollowService {

    private final FollowRepository followRepository;

    public void follow(UUID followerId, UUID followingId) {
        if (followerId.equals(followingId) || followRepository.existsByFollowerIdAndFollowingId(followerId, followingId)) {
            return;
        }

        Follow follow = Follow.builder()
                .followerId(followerId)
                .followingId(followingId)
                .followedAt(OffsetDateTime.now())
                .build();

        followRepository.save(follow);
    }

    public void unfollow(UUID followerId, UUID followingId) {
        followRepository.deleteByFollowerIdAndFollowingId(followerId, followingId);
    }

    public boolean isFollowing(UUID followerId, UUID followingId) {
        return followRepository.existsByFollowerIdAndFollowingId(followerId, followingId);
    }

    public List<Follow> getFollowers(UUID userId) {
        return followRepository.findAllByFollowingId(userId);
    }

    public List<Follow> getFollowing(UUID userId) {
        return followRepository.findAllByFollowerId(userId);
    }
}
