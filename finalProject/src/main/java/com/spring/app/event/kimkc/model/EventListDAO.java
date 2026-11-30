package com.spring.app.event.kimkc.model;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.spring.app.classify.kimkc.domain.RecipeDTO;
import com.spring.app.event.kimkc.domain.EntryDTO;
import com.spring.app.event.kimkc.domain.EventListDTO;

@Mapper
public interface EventListDAO {

	// 이벤트 상세정보 가져오기
	EventListDTO getEventDetail(int eventseq);

	// 이벤트 참여 레시피 리스트 가져오기
	List<EntryDTO> getEntryList(int eventseq);

	//이미 참여한 이벤트인지 검사하기
	int hasUserEnteredEvent(@Param("eventseq") long eventseq, 
							@Param("userseq") long userseq);

	// 이벤트 참여하기 위해 내 레시피 목록 갖고오기
	List<RecipeDTO> getMyRecipeList(@Param("userseq")long userseq, @Param("searchWord")String searchWord);

	// 이벤트에 레시피 응모하기
	int insertEntry(Map<String, Integer> paraMap);

	
}
