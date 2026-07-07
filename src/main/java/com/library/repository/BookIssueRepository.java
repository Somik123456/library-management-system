package com.library.repository;

import com.library.model.BookIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookIssueRepository extends JpaRepository<BookIssue, Long> {

    List<BookIssue> findByMemberId(Long memberId);

    List<BookIssue> findByBookId(Long bookId);

    List<BookIssue> findByStatus(BookIssue.IssueStatus status);

    Optional<BookIssue> findByBookIdAndMemberIdAndStatus(Long bookId, Long memberId, BookIssue.IssueStatus status);

    long countByMemberIdAndStatus(Long memberId, BookIssue.IssueStatus status);

    @Query("SELECT bi FROM BookIssue bi WHERE bi.status = 'ACTIVE' AND bi.dueDate < :today")
    List<BookIssue> findOverdueIssues(@Param("today") LocalDate today);
}
