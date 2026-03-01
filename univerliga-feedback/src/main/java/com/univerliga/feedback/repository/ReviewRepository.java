package com.univerliga.feedback.repository;

import com.univerliga.feedback.model.ContextType;
import com.univerliga.feedback.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, String> {

    Optional<Review> findByAuthorPersonIdAndTargetPersonIdAndContextTypeAndContextRefAndDeletedFalse(
            String authorPersonId, String targetPersonId, ContextType contextType, String contextRef);

    @EntityGraph(attributePaths = "tags")
    Optional<Review> findByIdAndDeletedFalse(String id);

    @EntityGraph(attributePaths = "tags")
    @Query("""
            select r from Review r
            where r.deleted = false
              and r.authorPersonId = :authorPersonId
              and (:contextType is null or r.contextType = :contextType)
              and (:contextRef is null or r.contextRef = :contextRef)
            """)
    Page<Review> findMy(@Param("authorPersonId") String authorPersonId,
                        @Param("contextType") ContextType contextType,
                        @Param("contextRef") String contextRef,
                        Pageable pageable);

    @EntityGraph(attributePaths = "tags")
    @Query("""
            select r from Review r
            where r.deleted = false
              and (:targetPersonId is null or r.targetPersonId = :targetPersonId)
              and (:contextType is null or r.contextType = :contextType)
              and (:contextRef is null or r.contextRef = :contextRef)
            """)
    Page<Review> findInbox(@Param("targetPersonId") String targetPersonId,
                           @Param("contextType") ContextType contextType,
                           @Param("contextRef") String contextRef,
                           Pageable pageable);

    @EntityGraph(attributePaths = "tags")
    @Query("""
            select r from Review r
            where r.deleted = false
              and (:targetPersonId is null or r.targetPersonId = :targetPersonId)
              and (:authorPersonId is null or r.authorPersonId = :authorPersonId)
              and (:contextType is null or r.contextType = :contextType)
              and (:contextRef is null or r.contextRef = :contextRef)
            """)
    Page<Review> findRaw(@Param("targetPersonId") String targetPersonId,
                         @Param("authorPersonId") String authorPersonId,
                         @Param("contextType") ContextType contextType,
                         @Param("contextRef") String contextRef,
                         Pageable pageable);
}
