package com.library.service;

import com.library.model.Book;
import com.library.model.BookIssue;
import com.library.model.Member;
import com.library.repository.BookIssueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookIssueService {

    private final BookIssueRepository bookIssueRepository;
    private final BookService bookService;
    private final MemberService memberService;

    private static final int MAX_ISSUES_STANDARD = 3;
    private static final int MAX_ISSUES_PREMIUM = 6;

    public BookIssue issueBook(Long bookId, Long memberId) {
        Book book = bookService.getBookById(bookId);
        Member member = memberService.getMemberById(memberId);

        if (member.getStatus() == Member.MemberStatus.SUSPENDED) {
            throw new RuntimeException("Member is suspended and cannot borrow books.");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new RuntimeException("No copies of '" + book.getTitle() + "' are currently available.");
        }

        long activeCount = bookIssueRepository.countByMemberIdAndStatus(memberId, BookIssue.IssueStatus.ACTIVE);
        int maxAllowed = member.getMembershipType() == Member.MembershipType.PREMIUM
                ? MAX_ISSUES_PREMIUM : MAX_ISSUES_STANDARD;
        if (activeCount >= maxAllowed) {
            throw new RuntimeException("Member has reached the maximum issue limit of " + maxAllowed + " books.");
        }

        bookIssueRepository.findByBookIdAndMemberIdAndStatus(bookId, memberId, BookIssue.IssueStatus.ACTIVE)
                .ifPresent(bi -> { throw new RuntimeException("Member already has this book issued."); });

        book.setAvailableCopies(book.getAvailableCopies() - 1);

        BookIssue issue = new BookIssue();
        issue.setBook(book);
        issue.setMember(member);
        issue.setStatus(BookIssue.IssueStatus.ACTIVE);
        return bookIssueRepository.save(issue);
    }

    public BookIssue returnBook(Long issueId) {
        BookIssue issue = getIssueById(issueId);
        if (issue.getStatus() == BookIssue.IssueStatus.RETURNED) {
            throw new RuntimeException("This book has already been returned.");
        }
        issue.setReturnDate(LocalDate.now());
        issue.setStatus(BookIssue.IssueStatus.RETURNED);

        Book book = issue.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        return bookIssueRepository.save(issue);
    }

    public BookIssue getIssueById(Long id) {
        return bookIssueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book issue record not found with id: " + id));
    }

    public List<BookIssue> getAllIssues() {
        return bookIssueRepository.findAll();
    }

    public List<BookIssue> getIssuesByMember(Long memberId) {
        memberService.getMemberById(memberId);
        return bookIssueRepository.findByMemberId(memberId);
    }

    public List<BookIssue> getIssuesByBook(Long bookId) {
        bookService.getBookById(bookId);
        return bookIssueRepository.findByBookId(bookId);
    }

    public List<BookIssue> getOverdueIssues() {
        return bookIssueRepository.findOverdueIssues(LocalDate.now());
    }

    public List<BookIssue> getIssuesByStatus(BookIssue.IssueStatus status) {
        return bookIssueRepository.findByStatus(status);
    }
}
