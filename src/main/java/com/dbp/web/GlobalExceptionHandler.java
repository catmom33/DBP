package com.dbp.web;

import java.net.URI;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.dbp.exception.BusinessException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 업무 오류(트리거/프로시저 메시지 포함)를 이전 화면으로 되돌려 보내며 에러 메시지로 보여준다.
 * 각 Controller에서 try/catch를 쓰지 않아도 된다.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(BusinessException e, HttpServletRequest request, RedirectAttributes ra) {
        ra.addFlashAttribute("error", e.getMessage());
        return "redirect:" + backPath(request);
    }

    /** Referer의 경로+쿼리만 사용 (외부 주소로 보내지 않음) */
    private static String backPath(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer != null) {
            try {
                URI uri = URI.create(referer);
                String path = uri.getRawPath();
                if (path != null && path.startsWith("/")) {
                    return uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery();
                }
            } catch (IllegalArgumentException ignored) {
                // 잘못된 Referer는 무시
            }
        }
        return "/spaces";
    }
}
