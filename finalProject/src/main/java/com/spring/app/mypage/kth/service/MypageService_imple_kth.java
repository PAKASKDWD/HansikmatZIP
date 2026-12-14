package com.spring.app.mypage.kth.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.Iterator;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.spring.app.member.kth.domain.MemberDTO_kth;
import com.spring.app.mypage.kth.model.MypageDAO_kth;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.core.ParameterizedTypeReference;
import com.spring.app.common.AES256;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class MypageService_imple_kth implements MypageService_kth {

    @Autowired
    private MypageDAO_kth dao;
    
    @Autowired private AES256 aes256;
    @Autowired private PasswordEncoder passwordEncoder;

    // 프로필 이미지 저장 폴더
    @Value("${file.profileimage-dir}")
    private String profileimageDir;

    // 포트원 V2 API Secret
    @Value("${portone.api-secret}")
    private String portoneApiSecret;
    
    @Value("${portone.channel-key}")
    private String portoneChannelKey;
    
    // 멤버십 결제 금액 (테스트용 100원)
    private static final int MEMBERSHIP_AMOUNT = 100;

    // 포트원 REST API 클라이언트
    private final RestClient portoneClient = RestClient.builder()
            .baseUrl("https://api.portone.io")
            .build();

    // 프로필 사진 등록 및 변경
    @Override
   
    @Transactional(value = "transactionManager_myspringboot_user", rollbackFor = Exception.class)
    public String uploadProfile(long userseq, MultipartFile profileImage) {

        // 트랜잭션 활성화 여부 확인
        checkTransaction();

        // 기존 프로필 사진 정보 조회
        MemberDTO_kth memberDto = dao.getProfile(userseq);

        if (memberDto == null) {
            throw new IllegalArgumentException("회원 정보가 존재하지 않습니다.");
        }

        String oldFilename = memberDto.getProfile_sysfilename();

        // 새로운 프로필 이미지 검증 및 저장
        String sysFilename = saveProfileImage(profileImage);

        // 트랜잭션 결과에 따른 파일 처리
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {

                @Override
                public void afterCommit() {

                    // DB 저장 성공 후 기존 사진 삭제
                    deleteProfileFile(oldFilename);
                }

                @Override
                public void afterCompletion(int status) {

                    // DB 롤백 시 새로 저장한 사진 삭제
                    if (status == STATUS_ROLLED_BACK) {
                        deleteProfileFile(sysFilename);
                    }
                }
            }
        );

        // 원본 파일명
        String orgFilename = profileImage.getOriginalFilename();

        if (orgFilename == null || orgFilename.isBlank()) {
            orgFilename = "profile";
        }

        // 원본 파일명에 포함된 경로 제거
        orgFilename = orgFilename.replace('\\', '/');
        orgFilename = orgFilename.substring(
                orgFilename.lastIndexOf('/') + 1);

        // DB에 저장할 데이터
        Map<String, Object> paraMap = new HashMap<>();

        paraMap.put("userseq", userseq);
        paraMap.put("profile_orgfilename", orgFilename);
        paraMap.put("profile_sysfilename", sysFilename);

        // 프로필 사진 정보 UPDATE
        int n = dao.updateProfile(paraMap);

        if (n != 1) {
            throw new IllegalStateException(
                    "프로필 사진 등록에 실패했습니다.");
        }

        return sysFilename;
    }


    // 기본 프로필로 변경
    @Override
   
    @Transactional(value = "transactionManager_myspringboot_user",rollbackFor = Exception.class)
    public void deleteProfile(long userseq) {

        checkTransaction();

        // 기존 프로필 사진 정보 조회
        MemberDTO_kth memberDto = dao.getProfile(userseq);

        if (memberDto == null) {
            throw new IllegalArgumentException(
                    "회원 정보가 존재하지 않습니다.");
        }

        String oldFilename = memberDto.getProfile_sysfilename();

        // DB의 프로필 사진 정보 초기화
        int n = dao.deleteProfile(userseq);

        if (n != 1) {
            throw new IllegalStateException(
                    "프로필 사진 삭제에 실패했습니다.");
        }

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {

                @Override
                public void afterCommit() {

                    // DB 변경 성공 후 기존 이미지 파일 삭제
                    deleteProfileFile(oldFilename);
                }
            }
        );
    }


    // 트랜잭션 활성화 여부 확인
    private void checkTransaction() {

        if (!TransactionSynchronizationManager.isActualTransactionActive()
                || !TransactionSynchronizationManager.isSynchronizationActive()) {

            throw new IllegalStateException(
                    "트랜잭션이 활성화되지 않았습니다.");
        }
    }


    // 프로필 이미지 검증 및 파일 저장
    private String saveProfileImage(MultipartFile profileImage) {

        // 파일 첨부 여부 확인
        if (profileImage == null || profileImage.isEmpty()) {
            throw new IllegalArgumentException("사진을 선택해주세요.");
        }

        // 파일 용량 제한 (5MB)
        if (profileImage.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "5MB 이하의 사진만 등록할 수 있습니다.");
        }

        Path savePath = null;

        try (InputStream fileInput = profileImage.getInputStream();
             ImageInputStream input =
                     ImageIO.createImageInputStream(fileInput)) {

            if (input == null) {
                throw new IllegalArgumentException(
                        "올바른 이미지가 아닙니다.");
            }

            Iterator<ImageReader> readers =
                    ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {
                throw new IllegalArgumentException(
                        "올바른 이미지가 아닙니다.");
            }

            ImageReader reader = readers.next();

            try {

                reader.setInput(input);

                // 실제 이미지 형식 확인
                String format = reader.getFormatName();

                if (!"JPEG".equalsIgnoreCase(format)
                        && !"PNG".equalsIgnoreCase(format)) {

                    throw new IllegalArgumentException(
                            "JPG, PNG 이미지만 등록할 수 있습니다.");
                }

                // 이미지 크기 제한
                if (reader.getWidth(0) > 4096
                        || reader.getHeight(0) > 4096) {

                    throw new IllegalArgumentException(
                            "이미지 크기는 4096px 이하여야 합니다.");
                }

                // 이미지 읽기
                BufferedImage image = reader.read(0);

                // 확장자 결정
                String extension =
                        "PNG".equalsIgnoreCase(format)
                        ? ".png" : ".jpg";

                // 중복되지 않는 시스템 파일명 생성
                String sysFilename =
                        UUID.randomUUID().toString() + extension;

                // 프로필 이미지 저장 폴더 경로
                Path uploadDir = Paths.get(profileimageDir)
                        .toAbsolutePath().normalize();

                // 폴더가 없으면 자동 생성
                Files.createDirectories(uploadDir);

                // 최종 파일 저장 경로
                savePath = uploadDir.resolve(sysFilename);

                // 이미지 파일 저장
                boolean saved = ImageIO.write(
                        image,
                        extension.equals(".png") ? "png" : "jpg",
                        savePath.toFile()
                );

                if (!saved) {
                    throw new IOException("이미지 저장 실패");
                }

                return sysFilename;

            } finally {

                reader.dispose();
            }

        } catch (IOException | RuntimeException e) {

            // 저장 실패 시 생성된 파일 삭제
            if (savePath != null) {

                try {
                    Files.deleteIfExists(savePath);

                } catch (IOException cleanupError) {
                    e.addSuppressed(cleanupError);
                }
            }

            if (e instanceof IllegalArgumentException) {
                throw (IllegalArgumentException) e;
            }

            throw new IllegalStateException(
                    "이미지 저장에 실패했습니다.", e);
        }
    }


    // 기존 프로필 이미지 파일 삭제
    private void deleteProfileFile(String sysFilename) {

        if (sysFilename == null || sysFilename.isBlank()) {
            return;
        }

        // UUID로 생성한 이미지 파일만 삭제 허용
        if (!sysFilename.matches(
                "(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png)")) {
            return;
        }

        try {

            Path uploadDir = Paths.get(profileimageDir)
                    .toAbsolutePath().normalize();

            Path filePath = uploadDir.resolve(sysFilename).normalize();

            // 프로필 이미지 폴더 외부 파일 삭제 방지
            if (!uploadDir.equals(filePath.getParent())) {
                return;
            }

            Files.deleteIfExists(filePath);

        } catch (IOException | RuntimeException e) {

            // 파일 삭제 실패 시 로그 출력
            e.printStackTrace();
        }
    }

	// 화면 출력용 프로필 사진 조회
	@Override
	public String getProfileFilename(long userseq) {
	
	    return dao.getProfileFilename(userseq);
	}
	
	
	 // 소개글 조회
    @Override
    public String getSummary(long userseq) {
        return dao.getSummary(userseq);
    }

    // 소개글 등록, 수정 및 삭제
    @Override
    @Transactional(value = "transactionManager_myspringboot_user", rollbackFor = Exception.class)
    public String updateSummary(long userseq, String summary) {
        if (summary == null || summary.length() > 100) {
            throw new IllegalArgumentException("소개글은 100자 이하로 입력해주세요.");
        }
        String value = summary.strip();
        Map<String, Object> paraMap = new HashMap<>();
        paraMap.put("userseq", userseq);
        paraMap.put("summary", value.isEmpty() ? null : value);
        if (dao.updateSummary(paraMap) != 1) {
            throw new IllegalStateException("소개글 저장에 실패했습니다.");
        }
        return value;
    }

    //레시피 개수 조회
    @Override
    public int getRecipeCount(long userseq) {
        return dao.getRecipeCount(userseq);
    }

    //팔로워 수 조회
    @Override
    public int getFollowerCount(long userseq) {
        return dao.getFollowerCount(userseq);
    }

    //팔로잉 수 조회
    @Override
    public int getFollowingCount(long userseq) {
        return dao.getFollowingCount(userseq);
    }

 // 내 레시피 전체 개수
    @Override
    public int getMyRecipeTotalCount(Map<String, Object> paraMap) {

        return dao.getMyRecipeTotalCount(paraMap);
    }


    // 내 레시피 목록 조회
    @Override
    public List<Map<String, Object>> getMyRecipes(
            Map<String, Object> paraMap) {

        return dao.getMyRecipes(paraMap);
    }


    // 게시 상태별 레시피 개수
    @Override
    public Map<String, Object> getMyRecipeCounts(long userseq) {

        return dao.getMyRecipeCounts(userseq);
    }
    
 // 내가 작성한 댓글 전체 개수 조회
    @Override
    public int getMyCommentTotalCount(Map<String, Object> paraMap) {
        return dao.getMyCommentTotalCount(paraMap);
    }


    // 내가 작성한 댓글 목록 조회
    @Override
    public List<Map<String, Object>> getMyComments(Map<String, Object> paraMap) {
        return dao.getMyComments(paraMap);
    }


    // 내가 작성한 요리후기 전체 개수 조회
    @Override
    public int getMyReviewTotalCount(Map<String, Object> paraMap) {
        return dao.getMyReviewTotalCount(paraMap);
    }


    // 내가 작성한 요리후기 목록 조회
    @Override
    public List<Map<String, Object>> getMyReviews(Map<String, Object> paraMap) {
        return dao.getMyReviews(paraMap);
    }
    
    
    
    // 작성한 댓글 및 받은 댓글 건수
    @Override
    public Map<String, Object> getMyCommentCounts(long userseq) {
        return dao.getMyCommentCounts(userseq);
    }

    // 작성한 후기 및 받은 후기 건수
    @Override
    public Map<String, Object> getMyReviewCounts(long userseq) {
        return dao.getMyReviewCounts(userseq);
    }
    
    
 // 기본 스크랩 폴더 생성
    @Override
    public int createDefaultScrapFolder(long userseq) {
        return dao.createDefaultScrapFolder(userseq);
    }

    // 스크랩 폴더 목록 조회
    @Override
    public List<Map<String, Object>> getScrapFolders(long userseq) {
        return dao.getScrapFolders(userseq);
    }

    // 스크랩 폴더 추가
    @Override
    public int createScrapFolder(Map<String, Object> paraMap) {
        return dao.createScrapFolder(paraMap);
    }

    // 스크랩 폴더 삭제
    @Override
    public int deleteScrapFolder(Map<String, Object> paraMap) {
        return dao.deleteScrapFolder(paraMap);
    }

    // 선택한 폴더 정보 조회
    @Override
    public Map<String, Object> getScrapFolder(Map<String, Object> paraMap) {
        return dao.getScrapFolder(paraMap);
    }

    // 폴더 내 레시피 전체 개수
    @Override
    public int getScrapRecipeTotalCount(Map<String, Object> paraMap) {
        return dao.getScrapRecipeTotalCount(paraMap);
    }

    // 폴더 내 레시피 목록 조회
    @Override
    public List<Map<String, Object>> getScrapRecipes(Map<String, Object> paraMap) {
        return dao.getScrapRecipes(paraMap);
    }

    // 레시피 스크랩 추가
    @Override
    public int addScrapRecipe(Map<String, Object> paraMap) {
        return dao.addScrapRecipe(paraMap);
    }

    // 레시피 스크랩 삭제
    @Override
    public int deleteScrapRecipe(Map<String, Object> paraMap) {
        return dao.deleteScrapRecipe(paraMap);
    }
    
    
    // 멤버십 정보 조회
    @Override
    public Map<String, Object> getMembership(long userseq) {

        return dao.getMembership(userseq);
    }


    // 멤버십 무료 전환 신청
    @Override
    @Transactional(
        value = "transactionManager_myspringboot_user",
        rollbackFor = Exception.class
    )
    public int cancelMembership(long userseq) {

        return dao.cancelMembership(userseq);
    }
    
    
    

    // 포트원 빌링키 조회 및 검증
    @Override
    public Map<String, Object> getBillingKeyInfo(
            String billingKey, long userseq) {

        try {

            Map<String, Object> result = portoneClient.get()
                    .uri("/billing-keys/{billingKey}", billingKey)
                    .header("Authorization", "PortOne " + portoneApiSecret)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            // 빌링키 발급 상태 확인
            if (result == null || !"ISSUED".equals(result.get("status"))) {
                throw new IllegalStateException(
                        "유효하지 않은 카드 등록 정보입니다.");
            }

            // 고객 식별값 확인
            if (!(result.get("customer") instanceof Map<?, ?> customer)
                    || !("member_" + userseq).equals(customer.get("id"))) {

                throw new IllegalStateException(
                        "회원 정보가 일치하지 않습니다.");
            }

            // 결제 채널 및 테스트 환경 확인
            if (!(result.get("channels") instanceof List<?> channels)
                    || channels.stream().noneMatch(channel ->
                        channel instanceof Map<?, ?> info
                        && portoneChannelKey.equals(info.get("key"))
                        && "TEST".equals(info.get("type")))) {

                throw new IllegalStateException(
                        "올바른 테스트 결제 채널이 아닙니다.");
            }

            return result;

        } catch (RestClientException e) {

            throw new IllegalStateException(
                    "카드 등록 정보를 확인할 수 없습니다.");
        }
    }
    
    
    
    
    // 멤버십 최초 결제 및 가입
    @Override
    @Transactional(
        value = "transactionManager_myspringboot_user",
        rollbackFor = Exception.class
    )
    public void subscribeMembership(
            long userseq, String billingKey, String issueId) {

        // 회원 잠금 및 동시 가입 방지
        if (dao.lockMembershipUser(userseq) == null) {
            throw new IllegalStateException(
                    "회원 정보가 존재하지 않습니다.");
        }

        // 기존 멤버십 확인
        if (dao.getMembership(userseq) != null) {
            throw new IllegalStateException(
                    "이미 이용 중인 멤버십이 있습니다.");
        }

        // 이미 사용된 빌링키 확인
        if (dao.countBillingKey(billingKey) > 0) {
            throw new IllegalStateException(
                    "이미 사용된 카드 등록 정보입니다.");
        }

        // 빌링키 검증
        Map<String, Object> billingKeyInfo =
                getBillingKeyInfo(billingKey, userseq);

        // 발급 요청 ID 검증
        if (!issueId.equals(billingKeyInfo.get("issueId"))) {
            throw new IllegalStateException(
                    "카드 등록 요청 정보가 일치하지 않습니다.");
        }

        // 동일한 발급 요청에는 동일한 결제 ID 사용
        String paymentId = issueId.replace("membership_", "plus_");

        // 결제 요청 정보
        Map<String, Object> paymentBody = new HashMap<>();

        paymentBody.put("billingKey", billingKey);
        paymentBody.put("channelKey", portoneChannelKey);
        paymentBody.put("orderName", "한식맛ZIP PLUS 멤버십");
        paymentBody.put("amount", Map.of("total", 100));
        paymentBody.put("currency", "KRW");
        paymentBody.put("customer", Map.of(
                "id", "member_" + userseq,
                "name", Map.of("full", "테스트회원"),
                "email", "test@example.com",
                "phoneNumber", "01000001234"
        ));

        // 포트원 최초 결제 요청
        try {

            portoneClient.post()
                    .uri("/payments/{paymentId}/billing-key", paymentId)
                    .header("Authorization",
                            "PortOne " + portoneApiSecret)
                    .contentType(
                            org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(paymentBody)
                    .retrieve()
                    .toBodilessEntity();

        }  catch (RestClientException e) {

            System.err.println("포트원 결제 요청 오류: "
                    + e.getClass().getSimpleName());

            if (e instanceof
                    org.springframework.web.client.RestClientResponseException ex) {

                System.err.println("HTTP 상태: "
                        + ex.getStatusCode());

                System.err.println("오류 응답: "
                        + ex.getResponseBodyAsString());
            }
        }

        // 포트원 결제 결과 조회
        Map<String, Object> payment;

        try {

            payment = portoneClient.get()
                    .uri("/payments/{paymentId}", paymentId)
                    .header("Authorization",
                            "PortOne " + portoneApiSecret)
                    .retrieve()
                    .body(new ParameterizedTypeReference<
                            Map<String, Object>>() {});

        } catch (RestClientException e) {

            throw new IllegalStateException(
                    "결제 결과를 확인할 수 없습니다. "
                    + "재결제하지 말고 관리자에게 문의해주세요.");
        }

        // 결제 상태 및 통화 검증
        if (payment == null
                || !"PAID".equals(payment.get("status"))
                || !"KRW".equals(payment.get("currency"))) {

            throw new IllegalStateException(
                    "멤버십 결제가 완료되지 않았습니다.");
        }

        // 실제 결제 금액 검증
        if (!(payment.get("amount") instanceof Map<?, ?> amount)
                || !(amount.get("total") instanceof Number total)
                || total.longValue() != 100) {
            throw new IllegalStateException("결제 금액이 일치하지 않습니다.");
        }

        // 결제 고객 검증
        if (!(payment.get("customer") instanceof Map<?, ?> customer)
                || !("member_" + userseq).equals(customer.get("id"))) {

            throw new IllegalStateException(
                    "결제 회원 정보가 일치하지 않습니다.");
        }

        // 멤버십 DB 저장
        Map<String, Object> paraMap = new HashMap<>();

        paraMap.put("userseq", userseq);
        paraMap.put("billingKey", billingKey);

        if (dao.insertMembership(paraMap) != 1) {

            throw new IllegalStateException(
                    "멤버십 저장에 실패했습니다. "
                    + "재결제하지 말고 관리자에게 문의해주세요.");
        }
    }
    
    
    
    @Override
    @Transactional(value = "transactionManager_myspringboot_user", rollbackFor = Exception.class)
    public int expireMembership() {
        return dao.expireMembership();
    }

    @Override
    public List<Map<String, Object>> getRenewalMemberships() {
        return dao.getRenewalMemberships();
    }

   
    @Override
    @Transactional(value = "transactionManager_myspringboot_user", rollbackFor = Exception.class)
    public void processRenewal(long userseq, long mbrseq) {
        if (dao.lockMembershipUser(userseq) == null) return;
        Map<String, Object> row = dao.lockRenewalMembership(mbrseq);
        if (row == null || ((Number) row.get("userseq")).longValue() != userseq) return;
        String billingKey = (String) row.get("billingKey");
        // DB에 저장된 결제 예정일을 사용하므로 재시작 후에도 같은 회차 ID가 유지된다.
        String paymentId = "renew_" + mbrseq + "_" + row.get("cycle");
        Map<String, Object> payment = findPayment(paymentId);
        if (payment == null) {
            getBillingKeyInfo(billingKey, userseq);
            Map<String, Object> body = new HashMap<>();
            body.put("billingKey", billingKey);
            body.put("channelKey", portoneChannelKey);
            body.put("orderName", "한식맛ZIP PLUS 멤버십 정기결제");
            body.put("amount", Map.of("total", MEMBERSHIP_AMOUNT));
            body.put("currency", "KRW");
            body.put("customer", Map.of("id", "member_" + userseq,
                    "name", Map.of("full", "테스트회원"), "email", "test@example.com",
                    "phoneNumber", "01000001234"));
            payment = findOrCharge(paymentId, body);
        }
        String status = String.valueOf(payment.get("status"));
        if ("FAILED".equals(status) || "CANCELLED".equals(status)) {
            if (dao.failMembership(mbrseq) != 1) throw new IllegalStateException("실패 상태 저장 오류");
            return;
        }
        if (!"PAID".equals(status)) throw new IllegalStateException("결제 상태 미확정: " + paymentId);
        if (!"KRW".equals(payment.get("currency"))
                || !(payment.get("amount") instanceof Map<?, ?> amount)
                || !(amount.get("total") instanceof Number total)
                || total.longValue() != MEMBERSHIP_AMOUNT
                || !(payment.get("customer") instanceof Map<?, ?> customer)
                || !("member_" + userseq).equals(customer.get("id"))) {
            throw new IllegalStateException("정기결제 검증 실패: " + paymentId);
        }
        if (dao.renewMembership(mbrseq) != 1) throw new IllegalStateException("이용 기간 갱신 실패");
    }

    
     // 포트원 결제 내역 조회
    private Map<String, Object> findPayment(String paymentId) {

        try {
            return portoneClient.get()
                    .uri("/payments/{paymentId}", paymentId)
                    .header("Authorization", "PortOne " + portoneApiSecret)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        } catch (org.springframework.web.client.RestClientResponseException e) {

            // 결제 내역이 존재하지 않는 경우
            if (e.getStatusCode().value() == 404) {
                return null;
            }

            throw e;
        }
    }
    
     // 기존 결제 내역 확인 및 정기결제 요청
    private Map<String, Object> findOrCharge(
            String paymentId, Map<String, Object> body) {

        // 중복 결제 방지를 위한 기존 결제 내역 조회
        Map<String, Object> payment = findPayment(paymentId);

        if (payment != null) {
            return payment;
        }

        // 포트원 빌링키 결제 요청
        try {
            portoneClient.post()
                    .uri("/payments/{paymentId}/billing-key", paymentId)
                    .header("Authorization", "PortOne " + portoneApiSecret)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException e) {

            System.err.println("정기결제 요청 오류: " + e.getMessage());
        }

        // 실제 결제 결과 확인
        payment = findPayment(paymentId);

        if (payment == null) {
            throw new IllegalStateException(
                    "정기결제 결과를 확인할 수 없습니다.");
        }

        return payment;
    }
    
    
    
    // 내가 작성한 노트 목록 조회
    @Override
    public List<Map<String, Object>> getMyNotes(long userseq) {

        return dao.getMyNotes(userseq);
    }


    // 노트 수정
    @Override
    @Transactional(
        value = "transactionManager_myspringboot_user",
        rollbackFor = Exception.class
    )
    public int updateNote(
            long userseq, long recipeseq, String content) {

        // 노트 내용 검증
        if (content == null || content.isBlank()
                || content.length() > 1000) {

            throw new IllegalArgumentException(
                    "노트는 1자 이상 1000자 이하로 작성해주세요.");
        }

        Map<String, Object> paraMap = new HashMap<>();

        paraMap.put("userseq", userseq);
        paraMap.put("recipeseq", recipeseq);
        paraMap.put("content", content.strip());

        return dao.updateNote(paraMap);
    }


    // 노트 삭제
    @Override
    @Transactional(
        value = "transactionManager_myspringboot_user",
        rollbackFor = Exception.class
    )
    public int deleteNote(long userseq, long recipeseq) {

        Map<String, Object> paraMap = new HashMap<>();

        paraMap.put("userseq", userseq);
        paraMap.put("recipeseq", recipeseq);

        return dao.deleteNote(paraMap);
    }
    
    // 회원정보 수정 페이지에 표시할 기존 회원정보 조회하기
    @Override
    public Map<String,Object> getMemberEditInfo(long userseq) {
        Map<String,Object> m = dao.getMemberEditInfo(userseq);
        if (m == null) return null;
        try {
            m.put("email",aes256.decrypt((String)m.get("email")));
            m.put("mobile",aes256.decrypt((String)m.get("mobile")));
            m.put("socialMember",m.remove("socialUserid") != null);
            return m;
        } catch(Exception e) { throw new IllegalStateException("회원정보 조회 실패",e); }
    }
    private String editEncrypt(String value) {
        try { return aes256.encrypt(value); }
        catch(Exception e) { throw new IllegalStateException("암호화 실패",e); }
    }
    
    
    @Override
    public boolean editNicknameExists(long userseq,String nickname) {
        return dao.countEditNickname(Map.of("userseq",userseq,"nickname",nickname.trim())) > 0;
    }
    
    
    @Override
    public boolean editEmailExists(long userseq,String email) {
        return dao.countEditEmail(Map.of("userseq",userseq,"email",editEncrypt(email.trim()))) > 0;
    }
    
    // 수정한 회원정보를 DB에 저장하기
    @Override
    @Transactional(value="transactionManager_myspringboot_user",rollbackFor=Exception.class)
    public void updateMemberEdit(long userseq,Map<String,String> fields,String verifiedEmail) {
        Map<String,Object> old = dao.lockMemberEdit(userseq);
        if(old == null) throw new IllegalArgumentException("회원정보가 없습니다.");
        boolean social = old.get("socialUserid") != null;
        String name = fields.getOrDefault("name","").trim();
        String nickname = fields.getOrDefault("nickname","").trim();
        String mobile = fields.getOrDefault("mobile","").trim();
        if(name.length()<2 || name.length()>10 || name.matches(".*[ㄱ-ㅎㅏ-ㅣ].*")) throw new IllegalArgumentException("이름을 확인해주세요.");
        if(nickname.length()<2 || nickname.length()>10 || nickname.matches(".*[ㄱ-ㅎㅏ-ㅣ].*")) throw new IllegalArgumentException("닉네임을 확인해주세요.");
        if(!mobile.matches("010[0-9]{8}")) throw new IllegalArgumentException("연락처를 확인해주세요.");
        if(editNicknameExists(userseq,nickname)) throw new IllegalArgumentException("이미 사용 중인 닉네임입니다.");
        Map<String,Object> m = new HashMap<>();
        m.put("userseq",userseq); m.put("name",name); m.put("nickname",nickname); m.put("mobile",editEncrypt(mobile));
        m.put("socialMember",social);
        if(!social) {
            String current = fields.getOrDefault("currentPassword","");
            if(current.isEmpty() || current.length()>200 || !passwordEncoder.matches(current,(String)old.get("passwd"))) throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
            String passwd = fields.getOrDefault("passwd","");
            String check = fields.getOrDefault("pwdcheck","");
            if(!passwd.equals(check)) throw new IllegalArgumentException("새 비밀번호 확인이 일치하지 않습니다.");
            if(!passwd.isEmpty()) {
                if(!passwd.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[!-/:-@\\[-`{-~])[!-~]{8,15}$")) throw new IllegalArgumentException("비밀번호 형식을 확인해주세요.");
                m.put("passwd",passwordEncoder.encode(passwd));
            }
            String email = fields.getOrDefault("email","").trim();
            if(!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || email.length()>127) throw new IllegalArgumentException("이메일 형식을 확인해주세요.");
            String encrypted = editEncrypt(email);
            if(!encrypted.equals(old.get("email"))) {
                if(!email.equals(verifiedEmail)) throw new IllegalArgumentException("변경할 이메일을 인증해주세요.");
                if(editEmailExists(userseq,email)) throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
                m.put("email",encrypted);
            }
        }
        if(dao.updateMemberEdit(m)!=1) throw new IllegalStateException("회원정보 수정 실패");
        // 기존 refresh token 폐기 (수정 성공 시 재로그인)
        dao.deleteEditRefreshToken(userseq);
    }

}

