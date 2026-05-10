package com.forumfrontier.repository;

import com.forumfrontier.model.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {
    List<Resource> findByApprovedTrue();
    Page<Resource> findByApprovedTrue(Pageable pageable);

    @Query("SELECT r FROM Resource r WHERE r.approved = true AND (r.title LIKE %:q% OR r.description LIKE %:q%)")
    List<Resource> searchResources(@Param("q") String query);
}
