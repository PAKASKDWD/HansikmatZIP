package com.spring.app.mypage.kth.model;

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



}
