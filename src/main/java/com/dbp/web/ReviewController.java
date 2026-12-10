package com.dbp.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.dbp.service.ReservationService;
import com.dbp.service.ReviewService;

@Controller
public class ReviewController {

    private final ReviewService reviewService;
    private final ReservationService reservationService;

    public ReviewController(ReviewService reviewService, ReservationService reservationService) {
        this.reviewService = reviewService;
        this.reservationService = reservationService;
    }

    // 화면: reviews/form.html (리뷰 작성) → ReservationService.getMyReservationView
    @GetMapping("/reviews/new")
    public String form(@RequestParam long reservationId,
                       @SessionAttribute(LoginMember.SESSION_KEY) LoginMember login,
                       Model model) {
        model.addAttribute("reservation", reservationService.getMyReservationView(reservationId, login.memberId()));
        return "reviews/form";
    }

    // 등록 버튼 → ReviewService.write → ReviewRepository.insert (TRG_REVIEW_AVG_RATING: 이용완료 검사 + 평균 평점 갱신)
    @PostMapping("/reviews")
    public String write(@RequestParam long reservationId,
                        @RequestParam int rating,
                        @RequestParam(required = false) String content,
                        @SessionAttribute(LoginMember.SESSION_KEY) LoginMember login,
                        RedirectAttributes ra) {
        reviewService.write(login.memberId(), reservationId, rating, content);
        ra.addFlashAttribute("success", "리뷰가 등록되었습니다.");
        return "redirect:/reservations";
    }

    // 삭제 버튼 → ReviewService.delete → ReviewRepository.delete (트리거가 평균 평점 재계산)
    @PostMapping("/reviews/{reviewId}/delete")
    public String delete(@PathVariable long reviewId,
                         @SessionAttribute(LoginMember.SESSION_KEY) LoginMember login,
                         RedirectAttributes ra) {
        reviewService.delete(login.memberId(), reviewId);
        ra.addFlashAttribute("success", "리뷰가 삭제되었습니다.");
        return "redirect:/mypage";
    }
}
