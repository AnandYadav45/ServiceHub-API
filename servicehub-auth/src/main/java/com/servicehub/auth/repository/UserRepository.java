package com.servicehub.auth.repository;

import com.servicehub.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByPhoneNumber(String phoneNumber);

    Optional<User> findByPhoneNumber(String phoneNumber);

    Optional<User> findByEmail(String email);

    @Query("""
    SELECT u.phoneNumber, u.email
    FROM User u
    WHERE u.phoneNumber = :phoneNumber
       OR u.email = :email
    """)
    List<Object[]> findExistingPhoneOrEmail(
            @Param("phoneNumber") String phoneNumber,
            @Param("email") String email
    );
}
