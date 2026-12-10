package com.dbp.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.dbp.service.ReservationService;

@Controller
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // 화면: reservations/list.html (내 예약) → ReservationService.getMyReservationViews
    @GetMapping("/reservations")
    public String myReservations(@SessionAttribute(LoginMember.SESSION_KEY) LoginMember login, Model model) {
        model.addAttribute("reservations", reservationService.getMyReservationViews(login.memberId()));
        return "reservations/list";
    }

    // 취소 버튼 → ReservationService.cancel → ReservationRepository.updateStatus (TRG_RESERVATION_CHECK: 24시간 제한)
    @PostMapping("/reservations/{reservationId}/cancel")
    public String cancel(@PathVariable long reservationId,
                         @SessionAttribute(LoginMember.SESSION_KEY) LoginMember login,
                         RedirectAttributes ra) {
        reservationService.cancel(reservationId, login.memberId());
        ra.addFlashAttribute("success", "예약이 취소되었습니다.");
        return "redirect:/reservations";
    }

    // (시연용) 이용완료 처리 버튼 → ReservationService.markCompleted → ReservationRepository.updateStatusByAdmin
    @PostMapping("/reservations/{reservationId}/complete")
    public String complete(@PathVariable long reservationId,
                           @SessionAttribute(LoginMember.SESSION_KEY) LoginMember login,
                           RedirectAttributes ra) {
        reservationService.markCompleted(reservationId, login.memberId());
        ra.addFlashAttribute("success", "이용완료로 처리되었습니다. 이제 리뷰를 작성할 수 있습니다.");
        return "redirect:/reservations";
    }
}
