package com.spring.app.rank.kth.controller;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import com.spring.app.rank.kth.service.RankService_kth;

@Controller
public class RankController_kth {
    private final RankService_kth service;
    
   

    public RankController_kth(RankService_kth service) {
        this.service = service;
    }

    @GetMapping("/rank")
    public String rank() {
        return "rank/kth/rank";
    }

    @ResponseBody
    @GetMapping("/rank/data")
    public List<Map<String, Object>> rankData(
            @RequestParam(name = "tab", defaultValue = "recipe") String tab,
            @RequestParam(name = "period", defaultValue = "daily") String period) {
        if (!Set.of("daily", "weekly", "monthly").contains(period)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "잘못된 집계 기간입니다.");
        }
        return switch (tab) {
            case "recipe" -> service.getRecipeRank(period);
            case "keyword" -> service.getKeywordRank(period);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "잘못된 랭킹 종류입니다.");
        };
    }
}
