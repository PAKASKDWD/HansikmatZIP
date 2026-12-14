package com.spring.app.mypage.kth.model;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.app.member.kth.domain.MemberDTO_kth;

@Repository
public class MypageDAO_imple_kth implements MypageDAO_kth {

    @Autowired
    private SqlSession sqlsession;


    // 회원의 기존 프로필 사진 정보 조회
    @Override
    public MemberDTO_kth getProfile(long userseq) {

        MemberDTO_kth memberDto =
                sqlsession.selectOne("mypage_kth.getProfile", userseq);

        return memberDto;
    }


    // 프로필 사진 등록 및 변경
    @Override
    public int updateProfile(Map<String, Object> paraMap) {

        int n = sqlsession.update(
                "mypage_kth.updateProfile", paraMap);

        return n;
    }


    // 기본 프로필로 변경
    @Override
    public int deleteProfile(long userseq) {

        int n = sqlsession.update(
                "mypage_kth.deleteProfile", userseq);

        return n;
    }

	// 화면 출력용 프로필 사진 조회
	@Override
	public String getProfileFilename(long userseq) {
	
	    String profileFilename = sqlsession.selectOne(
	            "mypage_kth.getProfileFilename", userseq);
	
	    return profileFilename;
	}
	
	//소개글 조회
	@Override
    public String getSummary(long userseq) {
        return sqlsession.selectOne("mypage_kth.getSummary", userseq);
    }

	//소개글 수정
    @Override
    public int updateSummary(Map<String, Object> paraMap) {
        return sqlsession.update("mypage_kth.updateSummary", paraMap);
    }

    //레시피 개수 조회
    @Override
    public int getRecipeCount(long userseq) {
        return sqlsession.selectOne("mypage_kth.getRecipeCount", userseq);
    }

    //팔로워 수 조회
    @Override
    public int getFollowerCount(long userseq) {
        return sqlsession.selectOne("mypage_kth.getFollowerCount", userseq);
    }

    //팔로잉 수 조회
    @Override
    public int getFollowingCount(long userseq) {
        return sqlsession.selectOne("mypage_kth.getFollowingCount", userseq);
    }

 // 내 레시피 전체 개수
    @Override
    public int getMyRecipeTotalCount(Map<String, Object> paraMap) {

        return sqlsession.selectOne(
            "mypage_kth.getMyRecipeTotalCount", paraMap
        );
    }


    // 내 레시피 목록 조회
    @Override
    public List<Map<String, Object>> getMyRecipes(
            Map<String, Object> paraMap) {

        return sqlsession.selectList(
            "mypage_kth.getMyRecipes", paraMap
        );
    }


    // 게시 상태별 레시피 개수
    @Override
    public Map<String, Object> getMyRecipeCounts(long userseq) {

        return sqlsession.selectOne(
            "mypage_kth.getMyRecipeCounts", userseq
        );
    }
    
    
    
 // 내가 작성한 댓글 전체 개수 조회
    @Override
    public int getMyCommentTotalCount(Map<String, Object> paraMap) {
        return sqlsession.selectOne("mypage_kth.getMyCommentTotalCount", paraMap);
    }


    // 내가 작성한 댓글 목록 조회
    @Override
    public List<Map<String, Object>> getMyComments(Map<String, Object> paraMap) {
        return sqlsession.selectList("mypage_kth.getMyComments", paraMap);
    }


    // 내가 작성한 요리후기 전체 개수 조회
    @Override
    public int getMyReviewTotalCount(Map<String, Object> paraMap) {
        return sqlsession.selectOne("mypage_kth.getMyReviewTotalCount", paraMap);
    }


    // 내가 작성한 요리후기 목록 조회
    @Override
    public List<Map<String, Object>> getMyReviews(Map<String, Object> paraMap) {
        return sqlsession.selectList("mypage_kth.getMyReviews", paraMap);
    }
    
    
    
    // 작성한 댓글 및 받은 댓글 건수
    @Override
    public Map<String, Object> getMyCommentCounts(long userseq) {
        return sqlsession.selectOne("mypage_kth.getMyCommentCounts", userseq);
    }

    // 작성한 후기 및 받은 후기 건수
    @Override
    public Map<String, Object> getMyReviewCounts(long userseq) {
        return sqlsession.selectOne("mypage_kth.getMyReviewCounts", userseq);
    }

 // 기본 스크랩 폴더 생성
    @Override
    public int createDefaultScrapFolder(long userseq) {
        return sqlsession.insert("mypage_kth.createDefaultScrapFolder", userseq);
    }

    // 스크랩 폴더 목록 조회
    @Override
    public List<Map<String, Object>> getScrapFolders(long userseq) {
        return sqlsession.selectList("mypage_kth.getScrapFolders", userseq);
    }

    // 스크랩 폴더 추가
    @Override
    public int createScrapFolder(Map<String, Object> paraMap) {
        return sqlsession.insert("mypage_kth.createScrapFolder", paraMap);
    }

    // 스크랩 폴더 삭제
    @Override
    public int deleteScrapFolder(Map<String, Object> paraMap) {
        return sqlsession.delete("mypage_kth.deleteScrapFolder", paraMap);
    }

    // 선택한 폴더 정보 조회
    @Override
    public Map<String, Object> getScrapFolder(Map<String, Object> paraMap) {
        return sqlsession.selectOne("mypage_kth.getScrapFolder", paraMap);
    }

    // 폴더 내 레시피 전체 개수
    @Override
    public int getScrapRecipeTotalCount(Map<String, Object> paraMap) {
        return sqlsession.selectOne("mypage_kth.getScrapRecipeTotalCount", paraMap);
    }

    // 폴더 내 레시피 목록 조회
    @Override
    public List<Map<String, Object>> getScrapRecipes(Map<String, Object> paraMap) {
        return sqlsession.selectList("mypage_kth.getScrapRecipes", paraMap);
    }

    // 레시피 스크랩 추가
    @Override
    public int addScrapRecipe(Map<String, Object> paraMap) {
        return sqlsession.insert("mypage_kth.addScrapRecipe", paraMap);
    }

    // 레시피 스크랩 삭제
    @Override
    public int deleteScrapRecipe(Map<String, Object> paraMap) {
        return sqlsession.delete("mypage_kth.deleteScrapRecipe", paraMap);
    }

    
 // 멤버십 정보 조회
    @Override
    public Map<String, Object> getMembership(long userseq) {

        return sqlsession.selectOne(
            "mypage_kth.getMembership", userseq
        );
    }


    // 멤버십 무료 전환 신청
    @Override
    public int cancelMembership(long userseq) {

        return sqlsession.update(
            "mypage_kth.cancelMembership", userseq
        );
    }
    
    
    
    
 // 멤버십 중복 가입 방지를 위한 회원 잠금
    @Override
    public Long lockMembershipUser(long userseq) {
        return sqlsession.selectOne(
                "mypage_kth.lockMembershipUser", userseq);
    }

    // 이미 사용된 빌링키 확인
    @Override
    public int countBillingKey(String billingKey) {
        return sqlsession.selectOne(
                "mypage_kth.countBillingKey", billingKey);
    }

    // 멤버십 최초 가입
    @Override
    public int insertMembership(Map<String, Object> paraMap) {
        return sqlsession.insert(
                "mypage_kth.insertMembership", paraMap);
    }
    
    
    
    @Override
    public int expireMembership() {
        return sqlsession.update("mypage_kth.expireMembership");
    }

    @Override
    public List<Map<String, Object>> getRenewalMemberships() {
        return sqlsession.selectList("mypage_kth.getRenewalMemberships");
    }

    @Override
    public Map<String, Object> lockRenewalMembership(long mbrseq) {
        return sqlsession.selectOne("mypage_kth.lockRenewalMembership", mbrseq);
    }

    @Override
    public int renewMembership(long mbrseq) {
        return sqlsession.update("mypage_kth.renewMembership", mbrseq);
    }

    @Override
    public int failMembership(long mbrseq) {
        return sqlsession.update("mypage_kth.failMembership", mbrseq);
    }

    @Override
    public int countActiveMembership(long userseq) {
        return sqlsession.selectOne("mypage_kth.countActiveMembership", userseq);
    }
    
    
    
    
    
    
    
    
 // 내가 작성한 노트 목록 조회
    @Override
    public List<Map<String, Object>> getMyNotes(long userseq) {

        return sqlsession.selectList(
                "mypage_kth.getMyNotes", userseq);
    }


    // 노트 수정
    @Override
    public int updateNote(Map<String, Object> paraMap) {

        return sqlsession.update(
                "mypage_kth.updateNote", paraMap);
    }


    // 노트 삭제
    @Override
    public int deleteNote(Map<String, Object> paraMap) {

        return sqlsession.delete(
                "mypage_kth.deleteNote", paraMap);
    }
    
    // 회원정보 수정 페이지에 표시할 기존 회원정보 조회하기
    @Override public Map<String,Object> getMemberEditInfo(long userseq) { 
    	
    	return sqlsession.selectOne("mypage_kth.getMemberEditInfo",userseq); 
    
    }
    
    @Override public Map<String,Object> lockMemberEdit(long userseq) { 
    	
    	return sqlsession.selectOne("mypage_kth.lockMemberEdit",userseq); 
    	
    }
    
    
    @Override public int countEditNickname(Map<String,Object> map) { 
    	
    	return sqlsession.selectOne("mypage_kth.countEditNickname",map); 
    	
    }
    
    
    @Override public int countEditEmail(Map<String,Object> map) { 
    	
    	return sqlsession.selectOne("mypage_kth.countEditEmail",map); 
    	
    }
    
    
    @Override public int updateMemberEdit(Map<String,Object> map) { 
    	
    	return sqlsession.update("mypage_kth.updateMemberEdit",map); 
    	
    }
    
    // 수정한 회원정보를 DB에 저장하기
    @Override public int deleteEditRefreshToken(long userseq) { 
    	
    	return sqlsession.delete("mypage_kth.deleteEditRefreshToken",userseq); 
    	
    }

}
