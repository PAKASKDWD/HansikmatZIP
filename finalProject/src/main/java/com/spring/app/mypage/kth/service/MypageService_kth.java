package com.spring.app.mypage.kth.service;

import java.util.List;
import java.util.Map;
import com.spring.app.member.kth.domain.MemberDTO_kth;

import org.jspecify.annotations.Nullable;
import org.springframework.web.multipart.MultipartFile;

public interface MypageService_kth {

   //프로필 업로드하기
   String uploadProfile(long userseq, MultipartFile profileImage);
    
   //프로필 사진 지우기
   void deleteProfile(long userseq);
   
   // 화면 출력용 프로필 사진 조회
   String getProfileFilename(long userseq);
   
   //소개글 조회
   String getSummary(long userseq);
       
   //소개글 수정
   String updateSummary(long userseq, String summary);
       
   //레시피 수 조회
   int getRecipeCount(long userseq);
       
   //팔로워 수 조회
   int getFollowerCount(long userseq);
      
   //팔로잉 수 조회
   int getFollowingCount(long userseq);
   
   // 내 레시피 전체 개수
   int getMyRecipeTotalCount(Map<String, Object> paraMap);

   // 내 레시피 목록 조회
   List<Map<String, Object>> getMyRecipes(Map<String, Object> paraMap);

   // 게시 상태별 레시피 개수
   Map<String, Object> getMyRecipeCounts(long userseq);
   
   // 내가 작성한 댓글 전체 개수 조회
   int getMyCommentTotalCount(Map<String, Object> paraMap);

   // 내가 작성한 댓글 목록 조회
   List<Map<String, Object>> getMyComments(Map<String, Object> paraMap);

   // 내가 작성한 요리후기 전체 개수 조회
   int getMyReviewTotalCount(Map<String, Object> paraMap);

   // 내가 작성한 요리후기 목록 조회
   List<Map<String, Object>> getMyReviews(Map<String, Object> paraMap);
   
   // 작성한 댓글 및 받은 댓글 건수
   Map<String, Object> getMyCommentCounts(long userseq);

   // 작성한 후기 및 받은 후기 건수
   Map<String, Object> getMyReviewCounts(long userseq);

   // 기본 스크랩 폴더 생성
   int createDefaultScrapFolder(long userseq);

   // 스크랩 폴더 목록 조회
   List<Map<String, Object>> getScrapFolders(long userseq);

   // 스크랩 폴더 추가
   int createScrapFolder(Map<String, Object> paraMap);

   // 스크랩 폴더 삭제
   int deleteScrapFolder(Map<String, Object> paraMap);

   // 선택한 폴더 정보 조회
   Map<String, Object> getScrapFolder(Map<String, Object> paraMap);

   // 폴더 내 레시피 전체 개수
   int getScrapRecipeTotalCount(Map<String, Object> paraMap);

   // 폴더 내 레시피 목록 조회
   List<Map<String, Object>> getScrapRecipes(Map<String, Object> paraMap);

   // 레시피 스크랩 추가
   int addScrapRecipe(Map<String, Object> paraMap);

   // 레시피 스크랩 삭제
   int deleteScrapRecipe(Map<String, Object> paraMap);
   
   // 멤버십 정보 조회
   Map<String, Object> getMembership(long userseq);

   // 멤버십 무료 전환 신청
   int cancelMembership(long userseq);
   
   // 포트원 빌링키 조회 및 검증
   Map<String, Object> getBillingKeyInfo(String billingKey, long userseq);
   
   // 멤버십 최초 결제 및 가입
   void subscribeMembership(
           long userseq, String billingKey, String issueId);
   
    int expireMembership();
    
    List<Map<String, Object>> getRenewalMemberships();
    
    void processRenewal(long userseq, long mbrseq);
   
   
   // 내가 작성한 노트 목록 조회
   List<Map<String, Object>> getMyNotes(long userseq);

   // 노트 수정
   int updateNote(long userseq, long recipeseq, String content);

   // 노트 삭제
   int deleteNote(long userseq, long recipeseq);
   
   // 회원정보 수정 페이지에 표시할 기존 회원정보 조회하기
   Map<String,Object> getMemberEditInfo(long userseq);
   
   //닉네임 변경
   boolean editNicknameExists(long userseq, String nickname);
   
   //이메일 변경
   boolean editEmailExists(long userseq, String email);
   
   // 수정한 회원정보를 DB에 저장하기
   void updateMemberEdit(long userseq, Map<String,String> fields, String verifiedEmail);

   // 닉네임 가져오기
   String getNickname(Long target_userseq);

   
}
