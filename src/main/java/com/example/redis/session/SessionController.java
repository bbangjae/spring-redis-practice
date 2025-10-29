package com.example.redis.session;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SessionController {

    // 톰캣에서 쿠키 만들어줌
    @GetMapping("/set")
    public String setSession(
        @RequestParam("q") String q,
        HttpSession session
    ) {
        session.setAttribute("q", q);
        return "Saved: " + q;
    }

    @GetMapping("/get")
    public String getSession(
        HttpSession session
    ) {
        return String.valueOf(session.getAttribute("q"));
    }
}
