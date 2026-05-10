package com.forumfrontier.repository;

import com.forumfrontier.model.Post;
import com.forumfrontier.model.Thread;
import com.forumfrontier.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByThreadAndParentPostIsNullOrderByCreatedAtAsc(Thread thread);
    List<Post> findByParentPost(Post parentPost);
    Page<Post> findByAuthor(User author, Pageable pageable);
    long countByThread(Thread thread);

    @Query("SELECT COUNT(p) FROM Post p WHERE p.author = :author")
    long countByAuthor(@Param("author") User author);
}
