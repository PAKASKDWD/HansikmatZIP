package com.spring.app.member.kth.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import org.springframework.beans.factory.annotation.Autowired;
import com.spring.app.common.AES256;
import com.spring.app.member.kth.domain.MemberDTO_kth;
import com.spring.app.member.kth.model.MemberDAO_kth;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Isolation;

@Service
public class KakaoService_kth {

    @Value("${kakao.client-id}")
    private String clientId;

    @Value("${kakao.client-secret}")
    private String clientSecret;

    @Value("${kakao.redirect-uri}")
    private String redirectUri;
    
    @Autowired
    private MemberDAO_kth dao;

    @Autowired
    private AES256 aes256;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    private final RestClient restClient = RestClient.create();

    // 카카오 Access Token 발급
    public String getAccessToken(String code) {

        MultiValueMap<String, String> params =
                new LinkedMultiValueMap<>();

        params.add("grant_type", "authorization_code");
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("redirect_uri", redirectUri);
        params.add("code", code);

        Map<?, ?> response = restClient.post()
                .uri("https://kauth.kakao.com/oauth/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(params)
                .retrieve()
                .body(Map.class);

        if (response == null || response.get("access_token") == null) {
            throw new IllegalStateException("카카오 토큰 발급 실패");
        }

        return (String) response.get("access_token");
    }
    
    
   // 카카오 회원 정보 조회
    public Map<?, ?> getKakaoUserInfo(String accessToken) {

        Map<?, ?> response = restClient.get()
                .uri("https://kapi.kakao.com/v2/user/me")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .body(Map.class);

        if (response == null || response.get("id") == null) {
            throw new IllegalStateException("카카오 회원 정보 조회 실패");
        }

        return response;
    }
    
 // 카카오 고유 ID로 회원 조회
    public MemberDTO_kth findBySocialUserid(String socialUserid) {

        return dao.findBySocialUserid(socialUserid);
    }


    // 이메일로 기존 회원 조회
    public MemberDTO_kth findByEmail(String email) {

        try {
            return dao.findByEmail(aes256.encrypt(email));
        } catch (Exception e) {
            throw new IllegalStateException("카카오 회원 이메일 조회 실패", e);
        }
    }
    

    
    
 // 카카오 신규 회원가입
    @Transactional(propagation = Propagation.REQUIRED,
                   isolation = Isolation.READ_COMMITTED,
                   rollbackFor = Throwable.class)
    public int insertKakaoMember(MemberDTO_kth mbrdto) throws Exception {

        int result = 0;

        // 카카오 회원 아이디 자동 생성을 위해 null 설정
        mbrdto.setUserid(null);

        // 임의의 비밀번호 생성
        String randomPasswd = UUID.randomUUID().toString();

        // 비밀번호 단방향 암호화 하기
        mbrdto.setPasswd(passwordEncoder.encode(randomPasswd));

        // 이메일 양방향 암호화 하기
        mbrdto.setEmail(aes256.encrypt(mbrdto.getEmail()));

        // 휴대폰번호 양방향 암호화 하기
        mbrdto.setMobile(aes256.encrypt(mbrdto.getMobile()));

        // tbl_user 테이블에 카카오 회원 저장하기
        int n1 = dao.insertKakaoMember(mbrdto);

        // tbl_authorities 테이블에 회원 권한 저장하기
        if (n1 == 1) {
            result = dao.insertAuthority(mbrdto.getUserseq());
        }

        if (result != 1) {
            throw new Exception("카카오 회원가입 실패");
        }

        return result;
    }
    
    // 닉네임 중복 검사
    public boolean isNicknameExists(String nickname) {

        return dao.nicknameDuplicateCheck(nickname) > 0;
    }
    
    
   // 기존 일반 회원의 카카오 계정 연동
    @Transactional(rollbackFor = Exception.class)
    public boolean linkKakaoAccount(long userseq, String email,
                                    String socialUserid, String passwd)
            throws Exception {

        // 이메일로 기존 회원 조회
        MemberDTO_kth member = findByEmail(email);

        // 연동 대상 회원 및 기존 연동 여부 확인
        if (member == null
                || member.getUserseq() != userseq
                || member.getSocial_userid() != null) {
            return false;
        }

        // 기존 회원의 비밀번호 일치 여부 확인
        if (!passwordEncoder.matches(passwd, member.getPasswd())) {
            return false;
        }

        // 카카오 고유 ID 중복 확인
        if (dao.findBySocialUserid(socialUserid) != null) {
            return false;
        }

        // 카카오 계정 연동 정보 저장
        return dao.linkKakaoAccount(
                userseq, aes256.encrypt(email), socialUserid) == 1;
    }
    
    
    
}