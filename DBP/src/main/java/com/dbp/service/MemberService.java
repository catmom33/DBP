package com.dbp.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dbp.exception.BusinessException;
import com.dbp.model.Member;
import com.dbp.model.Preference;
import com.dbp.repository.MemberRepository;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void signUp(Member input) {
        if (memberRepository.existsById(input.memberId())) {
            throw new BusinessException("이미 사용 중인 아이디입니다.");
        }
        Member toSave = new Member(input.memberId(), passwordEncoder.encode(input.password()),
                input.nickname(), input.name(), input.age(), input.gender());
        memberRepository.insert(toSave);
    }

    /** 로그인 성공 시 회원 정보 반환 (세션 저장은 Controller에서) */
    @Transactional(readOnly = true)
    public Member login(String memberId, String rawPassword) {
        Member m = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("아이디 또는 비밀번호가 올바르지 않습니다."));
        if (!passwordEncoder.matches(rawPassword, m.password())) {
            throw new BusinessException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        return m;
    }

    @Transactional
    public void updateProfile(String memberId, String nickname, Integer age, String gender) {
        if (memberRepository.updateProfile(memberId, nickname, age, gender) == 0) {
            throw new BusinessException("회원 정보를 찾을 수 없습니다.");
        }
    }

    /** ON DELETE CASCADE로 선호정보/예약/리뷰/즐겨찾기 함께 삭제 */
    @Transactional
    public void withdraw(String memberId) {
        if (memberRepository.delete(memberId) == 0) {
            throw new BusinessException("회원 정보를 찾을 수 없습니다.");
        }
    }

    @Transactional(readOnly = true)
    public List<Preference> getPreferences(String memberId) {
        return memberRepository.findPreferences(memberId);
    }

    @Transactional
    public void addPreference(Preference p) {
        memberRepository.insertPreference(p);
    }

    @Transactional
    public void removePreference(Preference p) {
        memberRepository.deletePreference(p);
    }
}
