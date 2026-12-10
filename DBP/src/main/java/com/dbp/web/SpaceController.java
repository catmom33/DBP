package com.dbp.web;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.dbp.model.ReservationResult;
import com.dbp.service.FavoriteService;
import com.dbp.service.ReservationService;
import com.dbp.service.SpaceService;

@Controller
public class SpaceController {

    private final SpaceService spaceService;
    private final ReservationService reservationService;
    private final FavoriteService favoriteService;

    public SpaceController(SpaceService spaceService, ReservationService reservationService,
                           FavoriteService favoriteService) {
        this.spaceService = spaceService;
        this.reservationService = reservationService;
        this.favoriteService = favoriteService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/spaces";
    }

    // 화면: spaces/list.html (공간 검색) → SpaceService.search → SpaceRepository.search
    @GetMapping("/spaces")
    public String list(@RequestParam(required = false) String region,
                       @RequestParam(required = false) String spaceType,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer minCapacity,
                       @RequestParam(required = false) Long maxPrice,
                       Model model) {
        model.addAttribute("spaces", spaceService.search(region, spaceType, keyword, minCapacity, maxPrice));
        model.addAttribute("region", region);
        model.addAttribute("spaceType", spaceType);
        model.addAttribute("keyword", keyword);
        model.addAttribute("minCapacity", minCapacity);
        model.addAttribute("maxPrice", maxPrice);
        return "spaces/list";
    }

    // 화면: spaces/detail.html (공간 상세 + 예약 현황 + 리뷰 + 예약 폼)
    //  → SpaceService.getSpace / getReviews, ReservationService.getSpaceSchedule, FavoriteService.isFavorite
    @GetMapping("/spaces/{spaceId}")
    public String detail(@PathVariable long spaceId,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                         @SessionAttribute(name = LoginMember.SESSION_KEY, required = false) LoginMember login,
                         Model model) {
        LocalDate target = (date != null) ? date : LocalDate.now();
        model.addAttribute("space", spaceService.getSpace(spaceId));
        model.addAttribute("reviews", spaceService.getReviews(spaceId));
        model.addAttribute("schedule", reservationService.getSpaceSchedule(spaceId, target));
        model.addAttribute("date", target);
        model.addAttribute("favorite", login != null && favoriteService.isFavorite(login.memberId(), spaceId));
        return "spaces/detail";
    }

    // spaces/detail.html 의 예약 버튼 → ReservationService.reserve → ReservationRepository.createByProcedure
    //  (PROC_CREATE_RESERVATION + TRG_RESERVATION_CHECK)
    @PostMapping("/spaces/{spaceId}/reserve")
    public String reserve(@PathVariable long spaceId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate useDate,
                          @RequestParam String startTime,
                          @RequestParam String endTime,
                          @RequestParam int peopleCount,
                          @SessionAttribute(LoginMember.SESSION_KEY) LoginMember login,
                          RedirectAttributes ra) {
        ReservationResult result = reservationService.reserve(
                login.memberId(), spaceId, useDate, startTime, endTime, peopleCount);
        ra.addFlashAttribute("success", "예약이 완료되었습니다. (예약번호 " + result.reservationId()
                + ", 결제금액 " + String.format("%,d", result.paymentAmount()) + "원)");
        return "redirect:/reservations";
    }
}
