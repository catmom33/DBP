package com.dbp.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.dbp.exception.BusinessException;
import com.dbp.model.Member;
import com.dbp.service.MemberService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final MemberService memberService;

    public AuthController(MemberService memberService) {
        this.memberService = memberService;
    }

    // 화면: login.html
    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) String next, Model model) {
        model.addAttribute("next", next);
        return "login";
    }

    // login.html 의 로그인 버튼 → MemberService.login → MemberRepository.findById
    @PostMapping("/login")
    public String login(@RequestParam String memberId,
                        @RequestParam String password,
                        @RequestParam(required = false) String next,
                        HttpServletRequest request) {
        Member m = memberService.login(memberId.trim(), password);

        request.getSession(true);
        request.changeSessionId(); // 세션 고정 공격 방지
        HttpSession session = request.getSession();
        session.setAttribute(LoginMember.SESSION_KEY, new LoginMember(m.memberId(), m.nickname()));

        return "redirect:" + safeNext(next);
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/spaces";
    }

    // 화면: signup.html
    @GetMapping("/signup")
    public String signupForm() {
        return "signup";
    }

    // signup.html 의 가입 버튼 → MemberService.signUp → MemberRepository.existsById / insert
    @PostMapping("/signup")
    public String signup(@RequestParam String memberId,
                         @RequestParam String password,
                         @RequestParam String nickname,
                         @RequestParam String name,
                         @RequestParam(required = false) Integer age,
                         @RequestParam(required = false) String gender,
                         RedirectAttributes ra) {
        if (memberId.isBlank() || password.isBlank() || nickname.isBlank() || name.isBlank()) {
            throw new BusinessException("아이디, 비밀번호, 닉네임, 이름은 필수입니다.");
        }
        memberService.signUp(new Member(memberId.trim(), password, nickname.trim(), name.trim(), age,
                (gender == null || gender.isBlank()) ? null : gender));
        ra.addFlashAttribute("success", "회원가입이 완료되었습니다. 로그인해 주세요.");
        return "redirect:/login";
    }

    /** 같은 사이트 내부 경로만 허용 */
    private static String safeNext(String next) {
        if (next != null && next.startsWith("/") && !next.startsWith("//") && !next.contains("\\")) {
            return next;
        }
        return "/spaces";
    }
}
