package com.spring.app.member.kth.controller;


import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.util.UriComponentsBuilder;

import com.spring.app.member.kth.service.KakaoService_kth;

import jakarta.servlet.http.HttpSession;

import com.spring.app.member.kth.domain.MemberDTO_kth;
import org.springframework.ui.Model;


import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.spring.app.member.kth.service.MemberService_kth;
import com.spring.app.member.kth.security.JwtToken_kth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class KakaoController_kth {
	
		@Autowired
		private KakaoService_kth kakaoService;

	    @Value("${kakao.client-id}")
	    private String clientId;

	    @Value("${kakao.redirect-uri}")
	    private String redirectUri;

	    @Autowired
	    private MemberService_kth memberService;
	    
	    
	    // 카카오 로그인 요청
	    @GetMapping("/auth/kakao/login")
	    public String kakaoLogin(HttpSession session) {

	        // 위조된 인증 요청을 방지하기 위한 state 생성
	        String state = UUID.randomUUID().toString();

	        // state를 세션에 저장하기
	        session.setAttribute("kakaoState", state);
	     // 이전 카카오 회원가입 임시 정보 제거
	        session.removeAttribute("kakaoSocialUserid");
	        session.removeAttribute("kakaoEmail");
	        session.removeAttribute("kakaoRegisterTime");
	        
	      // 이전 카카오 계정 연동 임시 정보 제거
	        clearKakaoLinkSession(session);

	        // 카카오 인증 요청 URL 생성하기
	        String kakaoUrl = UriComponentsBuilder
	                .fromUriString("https://kauth.kakao.com/oauth/authorize")
	                .queryParam("response_type", "code")
	                .queryParam("client_id", clientId)
	                .queryParam("redirect_uri", redirectUri)
	                .queryParam("state", state)
	                .queryParam("prompt", "login")
	                .build()
	                .encode()
	                .toUriString();

	        return "redirect:" + kakaoUrl;
	    }
	    
	    
	 // 카카오 로그인 Callback
	    @GetMapping("/auth/kakao/callback")
	    //@ResponseBody
	    public String kakaoCallback(
	            @RequestParam(value = "code", required = false) String code,
	            @RequestParam(value = "state", required = false) String state,
	            HttpSession session,
	            HttpServletRequest request,
	            HttpServletResponse response,
	            Model model) {

	    	

	    	// 세션에 저장된 state 가져오기
	    	String savedState = (String) session.getAttribute("kakaoState");

	    	// state 일회성 사용을 위해 제거
	    	session.removeAttribute("kakaoState");

	    	// state 검증
	    	if (savedState == null || !savedState.equals(state)) {
	    	    return "redirect:/login";
	    	}

	    	// 인가 코드 확인
	    	if (code == null || code.isBlank()) {
	    	    return "redirect:/login";
	    	}
	    	
	    	// 카카오 Access Token 발급
	    	String accessToken = kakaoService.getAccessToken(code);
	    	
	    	// 카카오 회원 정보 조회
	    	Map<?, ?> kakaoUserInfo = kakaoService.getKakaoUserInfo(accessToken);

	    	// 카카오 회원 고유 ID
	    	String socialUserid = String.valueOf(kakaoUserInfo.get("id"));

	    	// 카카오 계정 정보
	    	Map<?, ?> kakaoAccount =
	    	        (Map<?, ?>) kakaoUserInfo.get("kakao_account");

	    	if (kakaoAccount == null || kakaoAccount.get("email") == null) {
	    	    return "redirect:/login";
	    	}

	    	// 카카오 이메일
	    	String email = (String) kakaoAccount.get("email");

	    	// 카카오 이메일 유효성 및 인증 여부 확인
	    	if (!Boolean.TRUE.equals(kakaoAccount.get("is_email_valid"))
	    	        || !Boolean.TRUE.equals(kakaoAccount.get("is_email_verified"))) {
	    	    return "redirect:/login";
	    	}

	    	// 카카오 고유 ID로 기존 회원 조회
	    	MemberDTO_kth member = kakaoService.findBySocialUserid(socialUserid);

	    	if (member != null) {

	    	    return completeKakaoLogin(
	    	            socialUserid, request, response, model);
	    	}


	    	// 이메일로 기존 일반 회원 조회
	    	member = kakaoService.findByEmail(email);

	    	if (member != null) {

	    	    // 이미 다른 카카오 계정과 연동되어 있는 경우
	    	    if (member.getSocial_userid() != null) {
	    	        return "redirect:/login";
	    	    }

	    	    // 카카오 계정 연동에 필요한 정보를 세션에 임시 저장
	    	    session.setAttribute("kakaoLinkSocialUserid", socialUserid);
	    	    session.setAttribute("kakaoLinkEmail", email);
	    	    session.setAttribute("kakaoLinkUserseq", member.getUserseq());
	    	    session.setAttribute("kakaoLinkTime", System.currentTimeMillis());
	    	    session.setAttribute("kakaoLinkAttempts", 0);

	    	    // 카카오 계정 연동 페이지로 이동
	    	    return "redirect:/auth/kakao/link";
	    	}


	    	// 기존 회원 정보가 없는 경우
	    	// 신규 카카오 회원 정보를 세션에 임시 저장
	    	session.setAttribute("kakaoSocialUserid", socialUserid);
	    	session.setAttribute("kakaoEmail", email);
	    	session.setAttribute("kakaoRegisterTime", System.currentTimeMillis());

	    	// 카카오 추가 회원가입 페이지로 이동
	    	return "redirect:/auth/kakao/register";
	    }

	    
	    
	    // 카카오 추가 회원가입 페이지
	    @GetMapping("/auth/kakao/register")
	    public String kakaoRegister(HttpSession session, Model model) {

	        String socialUserid =
	                (String) session.getAttribute("kakaoSocialUserid");

	        String email =
	                (String) session.getAttribute("kakaoEmail");

	        Long registerTime =
	                (Long) session.getAttribute("kakaoRegisterTime");

	        // 카카오 인증 여부 및 유효시간(10분) 확인
	        if (socialUserid == null || email == null
	                || registerTime == null
	                || System.currentTimeMillis() - registerTime > 600000L) {

	            session.removeAttribute("kakaoSocialUserid");
	            session.removeAttribute("kakaoEmail");
	            session.removeAttribute("kakaoRegisterTime");

	            return "redirect:/login";
	        }

	        // 카카오 이메일을 회원가입 화면에 전달
	        model.addAttribute("kakaoEmail", email);

	        return "member/kth/kakaoRegister";
	    }
	    
	    
	   // 카카오 신규 회원가입 처리
	    @PostMapping("/auth/kakao/register")
	    public String kakaoRegisterEnd(
	            @RequestParam("name") String name,
	            @RequestParam("nickname") String nickname,
	            @RequestParam("mobile") String mobile,
	            HttpSession session,
	            RedirectAttributes redirectAttributes,
	            HttpServletRequest request,
	            HttpServletResponse response,
	            Model model) {

	        // 세션에 저장된 카카오 회원 정보 가져오기
	        String socialUserid =
	                (String) session.getAttribute("kakaoSocialUserid");

	        String email =
	                (String) session.getAttribute("kakaoEmail");

	        Long registerTime =
	                (Long) session.getAttribute("kakaoRegisterTime");

	        // 카카오 인증 여부 및 유효시간 확인
	        if (socialUserid == null || email == null
	                || registerTime == null
	                || System.currentTimeMillis() - registerTime > 600000L) {

	            session.removeAttribute("kakaoSocialUserid");
	            session.removeAttribute("kakaoEmail");
	            session.removeAttribute("kakaoRegisterTime");

	            return "redirect:/login";
	        }

	        // 입력값 앞뒤 공백 제거
	        name = name.trim();
	        nickname = nickname.trim();
	        mobile = mobile.trim();

	        // 이름 유효성 검사
	        if (name.length() < 2 || name.length() > 10
	                || name.matches(".*[ㄱ-ㅎㅏ-ㅣ].*")) {

	            redirectAttributes.addFlashAttribute(
	                    "message", "올바른 이름을 입력하세요.");

	            return "redirect:/auth/kakao/register";
	        }

	        // 닉네임 유효성 검사
	        if (nickname.length() < 2 || nickname.length() > 10
	                || nickname.matches(".*[ㄱ-ㅎㅏ-ㅣ].*")) {

	            redirectAttributes.addFlashAttribute(
	                    "message", "올바른 닉네임을 입력하세요.");

	            return "redirect:/auth/kakao/register";
	        }

	        // 휴대폰 번호 유효성 검사
	        if (!mobile.matches("^010[0-9]{8}$")) {

	            redirectAttributes.addFlashAttribute(
	                    "message", "올바른 휴대폰 번호를 입력하세요.");

	            return "redirect:/auth/kakao/register";
	        }

	        // 닉네임 중복 검사
	        if (kakaoService.isNicknameExists(nickname)) {

	            redirectAttributes.addFlashAttribute(
	                    "message", "이미 사용 중인 닉네임입니다.");

	            return "redirect:/auth/kakao/register";
	        }

	        // 카카오 고유 ID 및 이메일 중복 검사
	        if (kakaoService.findBySocialUserid(socialUserid) != null
	                || kakaoService.findByEmail(email) != null) {

	            session.removeAttribute("kakaoSocialUserid");
	            session.removeAttribute("kakaoEmail");
	            session.removeAttribute("kakaoRegisterTime");

	            return "redirect:/login";
	        }

	        // 카카오 신규 회원 정보 생성
	        MemberDTO_kth mbrdto = new MemberDTO_kth();

	        mbrdto.setSocial_userid(socialUserid);
	        mbrdto.setEmail(email);
	        mbrdto.setName(name);
	        mbrdto.setNickname(nickname);
	        mbrdto.setMobile(mobile);

	        try {

	            // 카카오 신규 회원가입
	            kakaoService.insertKakaoMember(mbrdto);

	        } catch (Exception e) {

	            e.printStackTrace(); // 추가
	            redirectAttributes.addFlashAttribute(
	                    "message", "카카오 회원가입에 실패했습니다.");

	            return "redirect:/auth/kakao/register";
	        }

	        // 회원가입 완료 후 세션 임시 정보 제거
	        session.removeAttribute("kakaoSocialUserid");
	        session.removeAttribute("kakaoEmail");
	        session.removeAttribute("kakaoRegisterTime");

	     // 회원가입 완료 후 카카오 자동 로그인
	        return completeKakaoLogin(
	                socialUserid, request, response, model);
	    }
	    
	 // 카카오 로그인 완료 처리
	    private String completeKakaoLogin(
	            String socialUserid,
	            HttpServletRequest request,
	            HttpServletResponse response,
	            Model model) {

	        // 카카오 회원 JWT 발급
	        JwtToken_kth jwtToken =
	                memberService.kakaoLogin(
	                        socialUserid, request, response);

	        // 토큰이 포함된 페이지 캐시 방지
	        response.setHeader("Cache-Control", "no-store");
	        response.setHeader("Referrer-Policy", "no-referrer");

	        // Access Token 관련 정보만 화면에 전달
	        model.addAttribute("grantType", jwtToken.getGrantType());
	        model.addAttribute("accessToken", jwtToken.getAccessToken());
	        model.addAttribute("accessTokenExpiresIn",
	                           jwtToken.getAccessTokenExpiresIn());
	        model.addAttribute("userseq", jwtToken.getUserseq());

	        return "member/kth/kakaoLoginComplete";
	    }
	    
	    
	 // 카카오 계정 연동 페이지
	    @GetMapping("/auth/kakao/link")
	    public String kakaoLink(HttpSession session, Model model) {

	        String socialUserid =
	                (String) session.getAttribute("kakaoLinkSocialUserid");

	        String email =
	                (String) session.getAttribute("kakaoLinkEmail");

	        Long userseq =
	                (Long) session.getAttribute("kakaoLinkUserseq");

	        Long linkTime =
	                (Long) session.getAttribute("kakaoLinkTime");

	        // 카카오 인증 여부 및 유효시간(10분) 확인
	        if (socialUserid == null || email == null
	                || userseq == null || linkTime == null
	                || System.currentTimeMillis() - linkTime > 600000L) {

	            clearKakaoLinkSession(session);

	            return "redirect:/login";
	        }

	        // 카카오 이메일을 계정 연동 화면에 전달
	        model.addAttribute("kakaoEmail", email);

	        return "member/kth/kakaoLink";
	    }
	    
	 // 카카오 계정 연동 임시 정보 제거
	    private void clearKakaoLinkSession(HttpSession session) {

	        session.removeAttribute("kakaoLinkSocialUserid");
	        session.removeAttribute("kakaoLinkEmail");
	        session.removeAttribute("kakaoLinkUserseq");
	        session.removeAttribute("kakaoLinkTime");
	        session.removeAttribute("kakaoLinkAttempts");
	    }


	    
	    // 카카오 회원가입 및 계정 연동 취소
	    @PostMapping("/auth/kakao/cancel")
	    public String kakaoCancel(HttpSession session) {

	        session.removeAttribute("kakaoState");

	        // 신규 회원가입 임시 정보 제거
	        session.removeAttribute("kakaoSocialUserid");
	        session.removeAttribute("kakaoEmail");
	        session.removeAttribute("kakaoRegisterTime");

	        // 계정 연동 임시 정보 제거
	        clearKakaoLinkSession(session);

	        return "redirect:/login";
	    }
	    
	    
	    // 카카오 계정 연동 처리
	    @PostMapping("/auth/kakao/link")
	    public String kakaoLinkEnd(
	            @RequestParam("passwd") String passwd,
	            HttpSession session,
	            HttpServletRequest request,
	            HttpServletResponse response,
	            RedirectAttributes redirectAttributes,
	            Model model) {

	        String socialUserid =
	                (String) session.getAttribute("kakaoLinkSocialUserid");

	        String email =
	                (String) session.getAttribute("kakaoLinkEmail");

	        Long userseq =
	                (Long) session.getAttribute("kakaoLinkUserseq");

	        Long linkTime =
	                (Long) session.getAttribute("kakaoLinkTime");

	        Integer attempts =
	                (Integer) session.getAttribute("kakaoLinkAttempts");

	        // 카카오 인증 정보 및 유효시간 확인
	        if (socialUserid == null || email == null
	                || userseq == null || linkTime == null
	                || attempts == null || attempts >= 5
	                || System.currentTimeMillis() - linkTime > 600000L) {

	            clearKakaoLinkSession(session);

	            return "redirect:/login";
	        }

	        // 비밀번호 검증 시도 횟수 증가
	        session.setAttribute("kakaoLinkAttempts", ++attempts);

	        boolean result;

	        try {

	            // 기존 회원 비밀번호 검증 및 카카오 계정 연동
	            result = kakaoService.linkKakaoAccount(
	                    userseq, email, socialUserid, passwd);

	        } catch (Exception e) {

	            redirectAttributes.addFlashAttribute(
	                    "linkError", "계정 연동 중 오류가 발생했습니다.");

	            return "redirect:/auth/kakao/link";
	        }

	        // 계정 연동 실패
	        if (!result) {

	            if (attempts >= 5) {

	                clearKakaoLinkSession(session);

	                return "redirect:/login";
	            }

	            redirectAttributes.addFlashAttribute(
	                    "linkError", "계정 정보를 확인해 주세요. 남은 시도 횟수: "
	                            + (5 - attempts) + "회");

	            return "redirect:/auth/kakao/link";
	        }

	        // 계정 연동 성공 후 임시 세션 정보 제거
	        clearKakaoLinkSession(session);

	        // JWT 발급 및 자동 로그인
	        return completeKakaoLogin(
	                socialUserid, request, response, model);
	    }
	    
	}

