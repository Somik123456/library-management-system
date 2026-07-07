package com.library.service;

import com.library.model.Member;
import com.library.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public Member getMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Member not found with id: " + id));
    }

    public Member registerMember(Member member) {
        if (memberRepository.existsByEmail(member.getEmail())) {
            throw new RuntimeException("A member with email " + member.getEmail() + " already exists.");
        }
        return memberRepository.save(member);
    }

    public Member updateMember(Long id, Member updated) {
        Member existing = getMemberById(id);
        existing.setName(updated.getName());
        existing.setPhone(updated.getPhone());
        existing.setMembershipType(updated.getMembershipType());
        // Email update allowed if not taken by another member
        if (!existing.getEmail().equals(updated.getEmail()) &&
            memberRepository.existsByEmail(updated.getEmail())) {
            throw new RuntimeException("Email already in use by another member.");
        }
        existing.setEmail(updated.getEmail());
        return memberRepository.save(existing);
    }

    public Member updateStatus(Long id, Member.MemberStatus status) {
        Member member = getMemberById(id);
        member.setStatus(status);
        return memberRepository.save(member);
    }

    public void deleteMember(Long id) {
        getMemberById(id); // validate exists
        memberRepository.deleteById(id);
    }

    public List<Member> getActiveMembers() {
        return memberRepository.findByStatus(Member.MemberStatus.ACTIVE);
    }
}
