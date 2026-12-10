package com.dbp.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.dbp.exception.BusinessException;
import com.dbp.model.Preference;
import com.dbp.service.MemberService;
import com.dbp.service.ReviewService;

import jakarta.servlet.http.HttpSession;

@Controller
public class MyPageController {

    private final MemberService memberService;
    private final ReviewService reviewService;

    public MyPageController(MemberService memberService, ReviewService reviewService) {
        this.memberService = memberService;
        this.reviewService = reviewService;
    }

    // 화면: mypage/index.html (프로필, 선호정보, 내 리뷰)
    //  → MemberService.getPreferences / ReviewService.getMyReviews
    @GetMapping("/mypage")
    public String index(@SessionAttribute(LoginMember.SESSION_KEY) LoginMember login, Model model) {
        model.addAttribute("preferences", memberService.getPreferences(login.memberId()));
        model.addAttribute("reviews", reviewService.getMyReviews(login.memberId()));
        return "mypage/index";
    }

    // 프로필 저장 → MemberService.updateProfile → MemberRepository.updateProfile
    @PostMapping("/mypage/profile")
    public String updateProfile(@RequestParam String nickname,
                                @RequestParam(required = false) Integer age,
                                @RequestParam(required = false) String gender,
                                @SessionAttribute(LoginMember.SESSION_KEY) LoginMember login,
                                HttpSession session,
                                RedirectAttributes ra) {
        if (nickname.isBlank()) {
            throw new BusinessException("닉네임을 입력해 주세요.");
        }
        memberService.updateProfile(login.memberId(), nickname.trim(), age,
                (gender == null || gender.isBlank()) ? null : gender);
        session.setAttribute(LoginMember.SESSION_KEY, new LoginMember(login.memberId(), nickname.trim()));
        ra.addFlashAttribute("success", "프로필이 수정되었습니다.");
        return "redirect:/mypage";
    }

    // 선호정보 추가 → MemberService.addPreference → MemberRepository.insertPreference
    @PostMapping("/mypage/preferences")
    public String addPreference(@RequestParam String attributeType,
                                @RequestParam String attributeValue,
                                @SessionAttribute(LoginMember.SESSION_KEY) LoginMember login,
                                RedirectAttributes ra) {
        if (attributeType.isBlank() || attributeValue.isBlank()) {
            throw new BusinessException("선호 항목과 값을 모두 입력해 주세요.");
        }
        memberService.addPreference(new Preference(login.memberId(), attributeType.trim(), attributeValue.trim()));
        ra.addFlashAttribute("success", "선호정보가 추가되었습니다.");
        return "redirect:/mypage";
    }

    // 선호정보 삭제 → MemberService.removePreference → MemberRepository.deletePreference
    @PostMapping("/mypage/preferences/delete")
    public String deletePreference(@RequestParam String attributeType,
                                   @RequestParam String attributeValue,
                                   @SessionAttribute(LoginMember.SESSION_KEY) LoginMember login,
                                   RedirectAttributes ra) {
        memberService.removePreference(new Preference(login.memberId(), attributeType, attributeValue));
        ra.addFlashAttribute("success", "선호정보가 삭제되었습니다.");
        return "redirect:/mypage";
    }

    // 회원 탈퇴 → MemberService.withdraw → MemberRepository.delete (ON DELETE CASCADE)
    @PostMapping("/mypage/withdraw")
    public String withdraw(@SessionAttribute(LoginMember.SESSION_KEY) LoginMember login, HttpSession session) {
        memberService.withdraw(login.memberId());
        session.invalidate();
        return "redirect:/spaces";
    }
}
