package com.netflix.clone.dao;

import com.netflix.clone.entities.User;
import com.netflix.clone.entities.Video;
import com.netflix.clone.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(@Email @NotBlank String email);

    Optional<User> findByVerificationToken(String verificationToken);

    Optional<User> findByPasswordResetToken(String token);

    long countByRoleAndActive(Role role, boolean b);

    @Query("SELECT u FROM User u WHERE "
            + "LOWER(u.fullName) LIKE LOWER(CONCAT('%',:search,'%')) "
            + "OR LOWER(u.email) LIKE LOWER(CONCAT('%',:search,'%'))")
    Page<User> searchUsers(String trim, Pageable pageable);

    long countByRole(Role role);

    @Query("Select v.id FROM User u JOIN u.watchlist v WHERE u.email = :email AND v.id IN :videoIds")
    Set<Long> findWatchlistVideoIds(@Param("email") String email,@Param("videoIds") List<Integer> videoIds);

    @Query("SELECT v FROM User u Join u.watchlist v " +
                "WHERE u.id = :userID AND v.published = true AND (" +
                "LOWER(v.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                "LOWER(v.description) LIKE LOWER(CONCAT('%', :search , '%')))")
    Page<Video> searchWatchlistByUserId(@Param("userID") int id,@Param("search") String search, Pageable pageable);

    @Query("SELECT v FROM User u JOIN u.watchlist v WHERE u.id = :userId AND v.published = true")
    Page<Video> findWatchlistByUserId(int userID, Pageable pageable);
}
