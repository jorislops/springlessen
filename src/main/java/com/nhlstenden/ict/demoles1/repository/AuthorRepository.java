package com.nhlstenden.ict.demoles1.repository;

import com.nhlstenden.ict.demoles1.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    @Query("SELECT a FROM Author a LEFT JOIN FETCH a.messages")
    List<Author> findAllIncludeMessages();

    List<Author> findByFirstnameContainingIgnoreCaseOrLastnameContainingIgnoreCase(String firstname, String lastname);

    @Query("SELECT a FROM Author a LEFT JOIN FETCH a.messages WHERE LOWER(a.firstname) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(a.lastname) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Author> findAuthorByNameContainingIgnoreCaseIncludeMessages(String name);
}
