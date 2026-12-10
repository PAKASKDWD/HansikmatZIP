package com.spring.app.event.kimkc.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;

import com.spring.app.event.kimkc.domain.EntryDTO;
import com.spring.app.event.kimkc.domain.EventListDTO;
import com.spring.app.kimkc.entity.KKCEntry;
import com.spring.app.kimkc.entity.KKCEvent;
import com.spring.app.recipe.kimkc.domain.RecipeDTO;

public interface EventListService {

	// 기본 페이지인 [진행중인 이벤트] 탭의 1페이지 이벤트 리스트 갖고오기
	Page<KKCEvent> getPageEvent(int currentShowPageNo, int sizePerPage, String status);

	// 이벤트 상세정보 가져오기
	EventListDTO getEventDetail(int eventseq);

	// 이벤트 참여 레시피 리스트 가져오기
	List<EntryDTO> getEntryList(int eventseq);

	// 페이지별 이벤트 참여 레시피 목록 갖고오기
	Page<KKCEntry> getPageEntry(int pageNo, int sizePerPage, int eventseq);

	// 이미 참여한 이벤트인지 검사하기
	int hasUserEnteredEvent(long eventseq, long userseq);

	// 이벤트 참여하기 위해 내 레시피 목록 갖고오기
	List<RecipeDTO> getMyRecipeList(long userseq, String searchWord);

	// 이벤트에 레시피 응모하기
	int insertEntry(Map<String, Integer> paraMap);

}
