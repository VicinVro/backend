package io.backend.demo.repository.profile;

import io.backend.demo.db.profile.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    Optional<UserProfile> findByPhoneNumber(String phoneNumber);

    Optional<UserProfile> findByUserName(String userName);

    Optional<String> findFullNameById(UUID id);

    List<UserProfile> findAllByPhoneNumberIn(Set<String> phoneNumbers);
}
