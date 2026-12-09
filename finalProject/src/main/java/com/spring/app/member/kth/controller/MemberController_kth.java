package com.spring.app.member.kth.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.spring.app.member.kth.domain.MemberDTO_kth;
import com.spring.app.member.kth.service.MemberService_kth;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.security.SecureRandom;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.servlet.http.HttpServletResponse;
import com.spring.app.member.kth.security.JwtToken_kth;

import org.springframework.web.bind.annotation.CookieValue;

@Controller
public class MemberController_kth {
	
	@Autowired
	private PasswordEncoder passwdEncoder; // com.spring.app.security.config.SecurityConfig 클래스에서 빈으로 생성해 두었다. 
	
	
	// 회원가입
	@GetMapping("/memberRegister")
	public String memberRegister(Authentication authentication) {

	    // 이미 로그인한 회원은 메인페이지로 이동
	    if(authentication != null && authentication.isAuthenticated()) {
	        return "redirect:/index";
	    }

	    return "member/kth/memberRegister";
	}
	
	// 카카오 로그인
	/* 	@GetMapping("/kakaoRegister")
		public String kakaoRegister(Authentication authentication) {

		    // 이미 로그인한 회원은 메인페이지로 이동
		    if(authentication != null && authentication.isAuthenticated()) {
		        return "redirect:/index";
		    }

		    return "member/kth/kakaoRegister";
		}
	 	*/
	
	   //카카오 로그인 예시
	 	@GetMapping("/kakaoRegister")
	 	public String kakaoRegister(Model model) {

	 	    model.addAttribute("kakaoEmail", "test@kakao.com");

	 	    return "member/kth/kakaoRegister";
	 	}
	
	// 로그인
	 //@GetMapping("/login")
	// public String login() {
	//		return "member/kth/login";
	//	}
		
		
		
		  @Autowired
		    private MemberService_kth service;


		    // 아이디 중복검사
		    @PostMapping("/member/useridCheck")
		    @ResponseBody
		    public Map<String, Boolean> useridCheck(@RequestParam("userid") String userid) {

		        Map<String, Boolean> map = new HashMap<>();

		        int n = service.idDuplicateCheck(userid);

		        if(n > 0) {
		            map.put("isExists", true);
		        }
		        else {
		            map.put("isExists", false);
		        }

		        return map;
		    }


		    // 닉네임 중복검사
		    @PostMapping("/member/nicknameCheck")
		    @ResponseBody
		    public Map<String, Boolean> nicknameCheck(@RequestParam("nickname") String nickname) {

		        Map<String, Boolean> map = new HashMap<>();

		        int n = service.nicknameDuplicateCheck(nickname);

		        if(n > 0) {
		            map.put("isExists", true);
		        }
		        else {
		            map.put("isExists", false);
		        }

		        return map;
		    }


		    // 이메일 중복검사
		    @PostMapping("/member/emailCheck")
		    @ResponseBody
		    public Map<String, Boolean> emailCheck(@RequestParam("email") String email) {

		        Map<String, Boolean> map = new HashMap<>();

		        int n = service.emailDuplicateCheck(email);

		        if(n > 0) {
		            map.put("isExists", true);
		        }
		        else {
		            map.put("isExists", false);
		        }

		        return map;
		    }
		    
		    
		    
		 // 이메일 인증번호 발송
		    @PostMapping("/member/sendEmail")
		    @ResponseBody
		    public Map<String, Boolean> sendEmail(@RequestParam("email") String email,
		                                          HttpSession session) {

		        Map<String, Boolean> map = new HashMap<>();

		        try {
		            // 기존 이메일 인증 정보 초기화
		            session.removeAttribute("emailVerified");
		            session.removeAttribute("verifiedEmail");
		            session.removeAttribute("certificationCode");
		            session.removeAttribute("certificationTime");
		            session.removeAttribute("certificationEmail");

		            // 인증번호 생성 및 이메일 발송
		            String certificationCode = service.sendEmail(email);

		            // 세션에 인증 정보 저장
		            session.setAttribute("certificationCode", certificationCode);
		            session.setAttribute("certificationEmail", email);
		            session.setAttribute("certificationTime", System.currentTimeMillis());
		            session.setAttribute("certificationAttempts", 0);

		            map.put("success", true);
		        }
		        catch(Exception e) {
		            e.printStackTrace();
		            map.put("success", false);
		        }

		        return map;
		    }
		    
		    
		    
		    
		 // 이메일 인증번호 확인
		    @PostMapping("/member/verifyEmail")
		    @ResponseBody
		    public Map<String, Boolean> verifyEmail(
		            @RequestParam("email") String email,
		            @RequestParam("certificationCode") String certificationCode,
		            HttpSession session) {

		        Map<String, Boolean> map = new HashMap<>();

		        String code = (String) session.getAttribute("certificationCode");
		        String savedEmail = (String) session.getAttribute("certificationEmail");
		        Long time = (Long) session.getAttribute("certificationTime");
		        Integer attempts = (Integer) session.getAttribute("certificationAttempts");

		        // 인증번호 발송 여부 확인
		        if(code == null || time == null || attempts == null) {
		            map.put("success", false);
		        }

		        // 인증 유효시간 5분 확인
		        else if(System.currentTimeMillis() - time > 5 * 60 * 1000) {
		            map.put("success", false);
		        }

		        // 인증 시도 횟수 확인
		        else if(attempts >= 5) {
		            map.put("success", false);
		        }

		        // 이메일 및 인증번호 일치 여부 확인
		        else if(code.equals(certificationCode) && email.equals(savedEmail)) {

		            session.setAttribute("emailVerified", true);
		            session.setAttribute("verifiedEmail", email);

		            session.removeAttribute("certificationCode");
		            session.removeAttribute("certificationTime");

		            map.put("success", true);
		        }
		        else {
		            session.setAttribute("certificationAttempts", attempts + 1);
		            map.put("success", false);
		        }

		        return map;
		    }
		    

			 // 회원가입 DB에 insert 하기
		    @PostMapping("/memberRegisterEnd")
		    @ResponseBody
		    public Map<String, Boolean> memberRegisterEnd(
		            MemberDTO_kth mbrdto, HttpSession session) {

		        Map<String, Boolean> map = new HashMap<>();

		        try {
		            // 이메일 인증 여부 확인
		            Boolean emailVerified =
		                (Boolean) session.getAttribute("emailVerified");

		            String verifiedEmail =
		                (String) session.getAttribute("verifiedEmail");

		            if(!Boolean.TRUE.equals(emailVerified)
		                    || !mbrdto.getEmail().equals(verifiedEmail)) {

		                map.put("success", false);
		                return map;
		            }

		            // 아이디, 닉네임, 이메일 중복 재검사
		            if(service.idDuplicateCheck(mbrdto.getUserid()) > 0
		                    || service.nicknameDuplicateCheck(mbrdto.getNickname()) > 0
		                    || service.emailDuplicateCheck(mbrdto.getEmail()) > 0) {

		                map.put("success", false);
		                return map;
		            }

		            // 사용자 비밀번호 암호화 하기
		            String hashedUserPwd =
		                passwdEncoder.encode(mbrdto.getPasswd());

		            mbrdto.setPasswd(hashedUserPwd);

		            // 회원정보 및 권한 저장
		            int n = service.insertMember(mbrdto);

		            if(n == 1) {
		                session.removeAttribute("emailVerified");
		                session.removeAttribute("verifiedEmail");

		                map.put("success", true);
		            }
		            else {
		                map.put("success", false);
		            }
		        }
		        catch(Exception e) {
		            e.printStackTrace();
		            map.put("success", false);
		        }

		        return map;
		    } 
				
		    
		 // 로그인 인증 form 페이지 보여주기
		    @GetMapping("/login")
		    public String login(HttpServletRequest request,
		                        Authentication authentication) {

		        // 이미 로그인한 회원은 메인페이지로 이동
		        if(authentication != null && authentication.isAuthenticated()) {
		            return "redirect:/index";
		        }

		        HttpSession session = request.getSession();
		        String contextPath = request.getContextPath();

		        // ★ noAuthenticated를 거쳐서 온 경우, 이미 저장된 prevURLPage가 있으면 그대로 유지!
		        if (session.getAttribute("prevURLPage") != null) {
		            return "member/kth/login";
		        }

		        // 일반 페이지에서 직접 '로그인' 버튼을 눌러 들어온 경우 (기존 로직)
		        String referer = request.getHeader("referer");
		        String baseURL = request.getScheme() + "://"
		                       + request.getServerName() + ":"
		                       + request.getServerPort();

		        if(referer == null ||
		           !referer.startsWith(baseURL + contextPath + "/") ||
		           referer.endsWith("/login") ||
		           referer.contains("/login?") ||
		           referer.endsWith("/memberRegister") ||
		           referer.contains("/memberRegister?") ||
		           referer.endsWith("/exception/noAuthentication")) {

		            referer = contextPath + "/index";
		        }

		        session.setAttribute("prevURLPage", referer);

		        return "member/kth/login";
		    }


		 // JWT 로그인 인증하기
		    @PostMapping("/auth/login")
		    @ResponseBody
		    public ResponseEntity<?> loginEnd(
		            @RequestBody MemberDTO_kth mbrdto,
		            HttpServletRequest request,
		            HttpServletResponse response,
		            HttpSession session) {

		        try {

		            // 로그인 인증 및 JWT 발급
		            JwtToken_kth jwtToken =
		                    service.login(mbrdto.getUserid(),
		                                  mbrdto.getPasswd(),
		                                  request, response);

		            // 로그인 이전 페이지 주소 가져오기
		            String prevURLPage =
		                    (String) session.getAttribute("prevURLPage");

		            if(prevURLPage == null) {
		                prevURLPage = request.getContextPath() + "/index";
		            }

		            session.removeAttribute("prevURLPage");

		         // JWT 및 이전 페이지 주소 반환하기
		            Map<String, Object> map = new HashMap<>();

		            map.put("grantType", jwtToken.getGrantType());
		            map.put("accessToken", jwtToken.getAccessToken());
		            map.put("accessTokenExpiresIn", jwtToken.getAccessTokenExpiresIn());
		            map.put("userseq", jwtToken.getUserseq());
		            //map.put("refreshToken", jwtToken.getRefreshToken());
		            map.put("prevURLPage", prevURLPage);

		            return ResponseEntity.ok(map);

		        }
		        catch(AuthenticationException e) {

		            Map<String, String> map = new HashMap<>();

		            map.put("message", "아이디 또는 비밀번호가 일치하지 않습니다.");

		            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(map);

		        }

		    }
		    
		 // JWT 토큰 재발급하기
		    @PostMapping("/auth/reissue")
		    @ResponseBody
		    public ResponseEntity<?> reissue(
		            @CookieValue(value = "refreshToken", required = false)
		            String refreshToken,
		            HttpServletRequest request,
		            HttpServletResponse response) {

		        try {

		            // JWT 토큰 재발급하기
		            JwtToken_kth jwtToken =
		                    service.reissue(refreshToken, request, response);

		         // 재발급된 Access Token 정보 반환하기
		            Map<String, Object> map = new HashMap<>();

		            map.put("grantType", jwtToken.getGrantType());
		            map.put("accessToken", jwtToken.getAccessToken());
		            map.put("accessTokenExpiresIn",
		                    jwtToken.getAccessTokenExpiresIn());
		            map.put("userseq", jwtToken.getUserseq());

		            return ResponseEntity.ok(map);

		        }
		        catch(AuthenticationException e) {

		            Map<String, String> map = new HashMap<>();

		            map.put("message", "로그인 인증이 만료되었습니다.");

		            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(map);

		        }
		    }
		    
		    
		   // JWT 로그아웃하기
		    @PostMapping("/auth/logout")
		    @ResponseBody
		    public ResponseEntity<?> logout(
		            @CookieValue(value = "refreshToken", required = false)
		            String refreshToken,
		            HttpServletRequest request,
		            HttpServletResponse response) {

		        // 로그아웃 처리하기
		        service.logout(refreshToken, request, response);

		        Map<String, Boolean> map = new HashMap<>();

		        map.put("success", true);

		        return ResponseEntity.ok(map);
		        
		        

		    }
		    
		 // 로그인이 필요한 페이지에 접근한 경우
		    @GetMapping("/exception/noAuthentication")
		    public String noAuthenticated(HttpServletRequest request, Model model) {

		        // 401 페이지로 튕기기 직전의 원래 페이지 주소(예: /chef/chef_list)를 세션에 저장
		        String referer = request.getHeader("referer");
		        String contextPath = request.getContextPath();
		        String baseURL = request.getScheme() + "://"
		                       + request.getServerName() + ":"
		                       + request.getServerPort();

		        if (referer != null && referer.startsWith(baseURL + contextPath + "/")) {
		            request.getSession().setAttribute("prevURLPage", referer);
		        }

		        model.addAttribute("message", "로그인이 필요한 서비스입니다.");
		        model.addAttribute("loc", "/login");

		        return "member/kth/securityMessage";
		    }


		    // 접근 권한이 없는 페이지에 접근한 경우
		    @GetMapping("/exception/accessDeny")
		    public String noAuthorized(Model model) {

		        model.addAttribute("message", "접근 권한이 없습니다.");
		        model.addAttribute("loc", "/index");

		        return "member/kth/securityMessage";
		    }
		    
		      
		    
		    
		 // 아이디 찾기
		    @PostMapping("/member/findUserid")
		    @ResponseBody
		    public Map<String, Object> findUserid(
		            @RequestParam("name") String name,
		            @RequestParam("email") String email) {

		        Map<String, Object> map = new HashMap<>();

		        // 입력값 확인
		        if(name.trim().isEmpty() || email.trim().isEmpty()) {
		            map.put("success", false);
		            return map;
		        }

		        // 이름과 이메일로 아이디 조회하기
		        String userid = service.findUserid(name.trim(), email.trim());

		        if(userid != null) {
		            map.put("success", true);
		            map.put("userid", userid);
		        }
		        else {
		            map.put("success", false);
		        }

		        return map;
		    }
		    
		    
		 // 비밀번호 찾기에서 이메일 인증번호 발송
		    @PostMapping("/member/sendPwdCode")
		    @ResponseBody
		    public Map<String, Object> sendPwdCode(
		            @RequestParam("userid") String userid,
		            @RequestParam("email") String email,
		            HttpSession session) {

		        Map<String, Object> result = new HashMap<>();

		        userid = userid.trim();
		        email = email.trim();

		        if(userid.isEmpty() || userid.length() > 100
		                || email.length() > 254
		                || !email.matches(
		                    "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

		            result.put("success", false);
		            return result;

		        }

		        synchronized(session) {

		            long now = System.currentTimeMillis();

		            Long lastSentAt =
		                (Long) session.getAttribute("pwdLastSentAt");

		            // 60초 이내 재발송 제한
		            if(lastSentAt != null && now - lastSentAt < 60000L) {

		                result.put("success", false);
		                return result;

		            }

		            clearPwdAuth(session);

		            session.setAttribute("pwdLastSentAt", now);

		            try {

		                // 아이디와 이메일이 일치하는 회원인지 확인
		                int n = service.checkPwdMember(userid, email);

		                // 계정 존재 여부가 응답에 드러나지 않도록 처리
		                if(n == 1) {

		                    String code = String.format(
		                        "%06d",
		                        new SecureRandom().nextInt(1000000)
		                    );

		                    service.sendPwdEmail(email, code);

		                    session.setAttribute("pwdCode", code);
		                    session.setAttribute("pwdUserid", userid);
		                    session.setAttribute("pwdEmail", email);

		                    session.setAttribute("pwdAttempts", 0);

		                }

		                long expiresAt =
		                    System.currentTimeMillis() + 300000L;

		                session.setAttribute("pwdExpiresAt", expiresAt);

		                result.put("success", true);
		                result.put("expiresAt", expiresAt);

		            }
		            catch(Exception e) {

		                clearPwdAuth(session);

		                result.put("success", false);

		            }

		        }

		        return result;

		    }
		    
		    
		    
		    // 비밀번호 찾기에서 인증번호 검증
		    @PostMapping("/member/verifyPwdCode")
		    @ResponseBody
		    public Map<String, Boolean> verifyPwdCode(
		            @RequestParam("userid") String userid,
		            @RequestParam("email") String email,
		            @RequestParam("code") String code,
		            HttpSession session) {

		        synchronized(session) {

		            String savedCode =
		                (String) session.getAttribute("pwdCode");

		            String savedUserid =
		                (String) session.getAttribute("pwdUserid");

		            String savedEmail =
		                (String) session.getAttribute("pwdEmail");

		            Long expiresAt =
		                (Long) session.getAttribute("pwdExpiresAt");

		            Integer attempts =
		                (Integer) session.getAttribute("pwdAttempts");

		            // 인증정보 존재 여부 및 유효시간 검사
		            if(savedCode == null
		                    || expiresAt == null
		                    || attempts == null
		                    || System.currentTimeMillis() >= expiresAt
		                    || attempts >= 5) {

		                clearPwdAuth(session);

		                return Map.of("success", false);

		            }

		            // 인증 시도 횟수 증가
		            session.setAttribute("pwdAttempts", attempts + 1);

		            // 인증번호 및 회원정보 비교
		            if(!code.matches("[0-9]{6}")
		                    || !code.equals(savedCode)
		                    || !userid.equals(savedUserid)
		                    || !email.equals(savedEmail)) {

		                if(attempts + 1 >= 5) {
		                    clearPwdAuth(session);
		                }

		                return Map.of("success", false);

		            }

		            // 인증 성공
		            session.setAttribute("pwdVerified", true);

		            // 비밀번호 변경 가능 시간 5분
		            session.setAttribute(
		                "pwdVerifiedExpiresAt",
		                System.currentTimeMillis() + 300000L
		            );

		            // 인증번호 재사용 방지
		            session.removeAttribute("pwdCode");
		            session.removeAttribute("pwdExpiresAt");
		            session.removeAttribute("pwdAttempts");

		            return Map.of("success", true);

		        }

		    }
			
		    
		    
		    
		   // 비밀번호 새로 변경
		    @PostMapping("/member/resetPwd")
		    @ResponseBody
		    public Map<String, Boolean> resetPwd(
		            @RequestParam("passwd") String passwd,
		            @RequestParam("passwdCheck") String passwdCheck,
		            HttpSession session) {

		        synchronized(session) {

		            Boolean verified =
		                (Boolean) session.getAttribute("pwdVerified");

		            String userid =
		                (String) session.getAttribute("pwdUserid");

		            String email =
		                (String) session.getAttribute("pwdEmail");

		            Long expiresAt =
		                (Long) session.getAttribute("pwdVerifiedExpiresAt");

		            // 이메일 인증 여부 확인
		            if(!Boolean.TRUE.equals(verified)
		                    || userid == null
		                    || email == null
		                    || expiresAt == null
		                    || System.currentTimeMillis() >= expiresAt) {

		                clearPwdAuth(session);

		                return Map.of("success", false);

		            }

		            // 서버에서도 비밀번호 유효성 검사
		            String regExp =
		                "^(?=.*[A-Za-z])(?=.*[0-9])(?=.*[!@#$%^&*()_+=-])[A-Za-z0-9!@#$%^&*()_+=-]{8,20}$";

		            if(!passwd.matches(regExp)
		                    || !passwd.equals(passwdCheck)) {

		                return Map.of("success", false);

		            }

		            // 인증 권한은 한 번만 사용
		            clearPwdAuth(session);

		            try {

		                int n = service.resetPwd(userid, email, passwd);

		                return Map.of("success", n == 1);

		            }
		            catch(Exception e) {

		                return Map.of("success", false);

		            }

		        }

		    }
		    
		    // 비밀번호 찾기 인증정보 제거
		    private void clearPwdAuth(HttpSession session) {

		        session.removeAttribute("pwdCode");
		        session.removeAttribute("pwdUserid");
		        session.removeAttribute("pwdEmail");
		        session.removeAttribute("pwdExpiresAt");
		        session.removeAttribute("pwdAttempts");
		        session.removeAttribute("pwdVerified");
		        session.removeAttribute("pwdVerifiedExpiresAt");

		    }
}
