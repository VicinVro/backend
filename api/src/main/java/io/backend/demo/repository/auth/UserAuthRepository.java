package io.backend.demo.repository.auth;

import io.backend.demo.db.auth.UserAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserAuthRepository extends JpaRepository<UserAuth, UUID> {
    Optional<UserAuth> findByEmail(String email);
    @Query("SELECT u FROM UserAuth u WHERE u.email IN :emails")
    List<UserAuth> findByEmailIn(@Param("emails") List<String> emails);
    Optional<UserAuth> findByEmailAndResetPasswordOtp(String email, String resetPasswordOtp);

    Optional<UserAuth> findByResetPasswordOtp(String resetPasswordOtp);

}
