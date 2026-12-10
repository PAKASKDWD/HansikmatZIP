package com.spring.app.event.kimkc.service;

import static com.spring.app.kimkc.entity.QKKCEntry.kKCEntry;
import static com.spring.app.kimkc.entity.QKKCEvent.kKCEvent;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.spring.app.event.kimkc.domain.EntryDTO;
import com.spring.app.event.kimkc.domain.EventListDTO;
import com.spring.app.event.kimkc.model.EventListDAO;
import com.spring.app.kimkc.entity.KKCEntry;
import com.spring.app.kimkc.entity.KKCEvent;
import com.spring.app.recipe.kimkc.domain.RecipeDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventListService_imple implements EventListService {

	
	private final JPAQueryFactory jPAQueryFactory;
	private final EventListDAO dao;
	
	
	// 기본 페이지인 [진행중인 이벤트] 탭의 1페이지 이벤트 리스트 갖고오기
	@Override
	public Page<KKCEvent> getPageEvent(int currentShowPageNo, int sizePerPage, String status) {

		
		Page<KKCEvent> page = Page.empty();
		
		Pageable pageable = PageRequest.of(currentShowPageNo-1, sizePerPage, Sort.by(Sort.Direction.DESC, "eventseq"));
		
		
		
		// 진행중, 종료 이벤트 구분하기
		LocalDate today = LocalDate.now();
		BooleanExpression condition = Expressions.TRUE;
		if(status.equals("ongoing")) {
			// status 가 ongoing 이면 "진행중"인것만
			condition = condition.and(kKCEvent.eventEnddate.goe(today));
		}
		else {
			condition = condition.and(kKCEvent.eventEnddate.lt(today));
		}
		
		
		// 이벤트 리스트 불러오기
		List<KKCEvent> eventList = jPAQueryFactory
				.selectFrom(kKCEvent)
				.where(condition)
				.offset(pageable.getOffset())
				.limit(pageable.getPageSize())
				.orderBy(kKCEvent.eventSeq.desc())
				.fetch();
		
		// 진행 또는 종료 이벤트 수
		Long total = jPAQueryFactory
				.select(kKCEvent.count())
				.from(kKCEvent)
				.where(condition)
				.fetchOne();
				
		page = new PageImpl<>(eventList, pageable, total);
		
		
		return page;
	}


	// ========================================================================================================================

	
	// 이벤트 상세 정보 가져오기
	@Override
	public EventListDTO getEventDetail(int eventseq) {
		EventListDTO eventDto = dao.getEventDetail(eventseq);
		return eventDto;
	}

	// 이벤트 참여자 목록 가져오기
	@Override
	public List<EntryDTO> getEntryList(int eventseq) {
		List<EntryDTO> entryList = dao.getEntryList(eventseq);
		return entryList;
	}


	// ========================================================================================================================
	
	
	// 페이지 별로 이벤트 참여 레시피 목록 갖고오기
	@Override
	public Page<KKCEntry> getPageEntry(int pageNo, int sizePerPage, int eventseq) {
		
		Page<KKCEntry> page = Page.empty();
		
		Pageable pageable = PageRequest.of(pageNo-1, sizePerPage, Sort.by(Sort.Direction.DESC, "entryseq"));
		
		BooleanExpression condition = Expressions.TRUE;
		condition = condition.and(kKCEntry.event.eventSeq.eq(Long.valueOf(eventseq)));
		
		// 참여 레시피 리스트 불러오기
		List<KKCEntry> entryList = jPAQueryFactory
				.selectFrom(kKCEntry)
				.join(kKCEntry.user).fetchJoin()
				.join(kKCEntry.recipe).fetchJoin()
				.where(condition)
				.offset(pageable.getOffset())
				.limit(pageable.getPageSize())
				.orderBy(kKCEntry.entrySeq.desc())
				.fetch();
		
		// 총 참여 레시피 수
		Long total = jPAQueryFactory
				.select(kKCEntry.count())
				.from(kKCEntry)
				.where(condition)
				.fetchOne();

		page = new PageImpl<>(entryList, pageable, total);
		
		return page;
	}

	// ========================================================================================================================
	
	
	// 이미 참여한 이벤트인지 검사하기
	@Override
	public int hasUserEnteredEvent(long eventseq, long userseq) {
		int n = dao.hasUserEnteredEvent(eventseq, userseq);
		return n;
	}


	// ========================================================================================================================
	
	// 이벤트 참여하기 위해 내 레시피 목록 갖고오기
	@Override
	public List<RecipeDTO> getMyRecipeList(long userseq, String searchWord) {
		List<RecipeDTO> myRecipeList = dao.getMyRecipeList(userseq, searchWord);
		return myRecipeList;
	}


	// ========================================================================================================================
	
	// 이벤트에 레시피 응모하기
	@Override
	public int insertEntry(Map<String, Integer> paraMap) {
		int n = dao.insertEntry(paraMap);
		return n;
	}
}
