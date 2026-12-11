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

@Service
public class MypageService_imple_kth implements MypageService_kth {

    @Autowired
    private MypageDAO_kth dao;

    // 프로필 이미지 저장 폴더
    @Value("${file.profileimage-dir}")
    private String profileimageDir;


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

}

