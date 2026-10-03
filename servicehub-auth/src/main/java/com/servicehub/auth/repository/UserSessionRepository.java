//package com.servicehub.auth.repository;
//
//import com.servicehub.auth.entity.UserSession;
//import com.servicehub.auth.enums.UserSessionStatus;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//import java.util.Optional;
//
//@Repository
//public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
//
//    Optional<UserSession> findBySessionId(String sessionId);
//
//    List<UserSession> findByUserIdOrderByLastSeenAtDesc(Long userId);
//
//    List<UserSession> findByUserIdAndStatus(
//            Long userId,
//            UserSessionStatus status
//    );
//
//    long countByUserIdAndStatus(
//            Long userId,
//            UserSessionStatus status
//    );
//}
