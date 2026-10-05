package com.servicehub.auth.repository;


import com.servicehub.auth.entity.LoginAttempt;
import com.servicehub.auth.enums.LoginAttemptType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

//    //Need to fix
////    @Query(" select * from login_attempts order by created_at desc ")
//    List<LoginAttempt> findByUserIdOrderByCreatedAtDesc(Long userId);
//
//    List<LoginAttempt> findByUsernameOrIdentifierOrderByCreatedAtDesc(
//            String usernameOrIdentifier
//    );
//
//    long countByUserIdAndAttemptType(
//            Long userId,
//            LoginAttemptType attemptType
//    );
}
