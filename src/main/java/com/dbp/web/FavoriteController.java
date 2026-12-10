package com.dbp.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.dbp.service.FavoriteService;

@Controller
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // 화면: favorites/list.html (즐겨찾기) → FavoriteService.getMyFavorites → FavoriteRepository.findSpacesByMember
    @GetMapping("/favorites")
    public String list(@SessionAttribute(LoginMember.SESSION_KEY) LoginMember login, Model model) {
        model.addAttribute("spaces", favoriteService.getMyFavorites(login.memberId()));
        return "favorites/list";
    }

    // 즐겨찾기 버튼 → FavoriteService.toggle → FavoriteRepository.exists / insert / delete
    @PostMapping("/favorites/{spaceId}/toggle")
    public String toggle(@PathVariable long spaceId,
                         @RequestParam(defaultValue = "detail") String from,
                         @SessionAttribute(LoginMember.SESSION_KEY) LoginMember login) {
        favoriteService.toggle(login.memberId(), spaceId);
        return "favorites".equals(from) ? "redirect:/favorites" : "redirect:/spaces/" + spaceId;
    }
}
