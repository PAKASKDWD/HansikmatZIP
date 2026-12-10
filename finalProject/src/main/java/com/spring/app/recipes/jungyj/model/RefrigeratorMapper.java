package com.spring.app.recipes.jungyj.model;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RefrigeratorMapper {
	
	// 페이지 진입 시 로그인한 회원이 저장해 둔 냉장고 재료 목록을 불러오기 위함
    List<String> selectIngredientsByUserseq(@Param("userseq") long userseq);

    // '냉장고 저장' 시 화면의 최종 선택 목록과 DB 상태를 1:1로 동기화하기 위함
    // 트랜잭션 안에서 기존 회원의 재료를 먼저 비운 뒤 현재 목록을 다시 저장
    int deleteIngredientsByUserseq(@Param("userseq") long userseq);

    // 회원의 냉장고 재료를 1건씩 안전하게 저장하기 위함
    // Oracle은 INSERT ALL에서 시퀀스 NEXTVAL이 중복 채번되는 문제가 있어 단건 INSERT를 반복 호출
    int insertIngredient(@Param("userseq") long userseq,
                         @Param("ingredientName") String ingredientName);
}
