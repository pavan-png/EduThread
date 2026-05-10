package com.forumfrontier.repository;

import com.forumfrontier.model.Category;
import com.forumfrontier.model.Thread;
import com.forumfrontier.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ThreadRepository extends JpaRepository<Thread, Long> {
    Page<Thread> findAllByOrderByPinnedDescCreatedAtDesc(Pageable pageable);
    Page<Thread> findByCategoryOrderByPinnedDescCreatedAtDesc(Category category, Pageable pageable);
    Page<Thread> findByAuthor(User author, Pageable pageable);
    List<Thread> findByPinnedTrue();
    List<Thread> findTop5ByOrderByViewCountDesc();
    List<Thread> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT t FROM Thread t WHERE t.title LIKE %:query% OR t.content LIKE %:query%")
    Page<Thread> searchThreads(@Param("query") String query, Pageable pageable);

    @Modifying
    @Query("UPDATE Thread t SET t.viewCount = t.viewCount + 1 WHERE t.id = :id")
    void incrementViewCount(@Param("id") Long id);

    @Query("SELECT COUNT(t) FROM Thread t WHERE t.category = :category")
    long countByCategory(@Param("category") Category category);

    @Query("SELECT t FROM Thread t WHERE t.type = :type ORDER BY t.createdAt DESC")
    List<Thread> findByType(@Param("type") Thread.ThreadType type);
}
