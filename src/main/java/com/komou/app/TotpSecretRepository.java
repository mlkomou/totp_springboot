package com.komou.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TotpSecretRepository extends JpaRepository<TotpSecret, Long> {
    Optional<TotpSecret> findByUserIdAndIsEnabled(Long userId, Boolean isEnabled);
    Optional<TotpSecret> findByUserId(Long userId);
    void deleteByUserId(Long userId);
}