package com.library.controller;

import com.library.model.BookIssue;
import com.library.service.BookIssueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
public class BookIssueController {

    private final BookIssueService bookIssueService;

    @GetMapping
    public ResponseEntity<List<BookIssue>> getAllIssues() {
        return ResponseEntity.ok(bookIssueService.getAllIssues());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookIssue> getIssue(@PathVariable Long id) {
        return ResponseEntity.ok(bookIssueService.getIssueById(id));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<BookIssue>> getOverdue() {
        return ResponseEntity.ok(bookIssueService.getOverdueIssues());
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<BookIssue>> getIssuesByMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(bookIssueService.getIssuesByMember(memberId));
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<BookIssue>> getIssuesByBook(@PathVariable Long bookId) {
        return ResponseEntity.ok(bookIssueService.getIssuesByBook(bookId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<BookIssue>> getIssuesByStatus(@PathVariable BookIssue.IssueStatus status) {
        return ResponseEntity.ok(bookIssueService.getIssuesByStatus(status));
    }

    @PostMapping("/issue")
    public ResponseEntity<BookIssue> issueBook(@RequestParam Long bookId, @RequestParam Long memberId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookIssueService.issueBook(bookId, memberId));
    }

    @PatchMapping("/{id}/return")
    public ResponseEntity<Map<String, Object>> returnBook(@PathVariable Long id) {
        BookIssue issue = bookIssueService.returnBook(id);
        double fine = issue.calculateFine();
        return ResponseEntity.ok(Map.of(
                "message", "Book returned successfully.",
                "issueId", issue.getId(),
                "returnDate", issue.getReturnDate().toString(),
                "fine", fine > 0 ? String.format("%.2f overdue fine (Rs. 5/day)", fine) : "No fine"
        ));
    }
}
