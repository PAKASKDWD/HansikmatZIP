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


}
