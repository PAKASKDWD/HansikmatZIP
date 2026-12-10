package com.spring.app.recipes.jungyj.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.recipes.jungyj.model.RefrigeratorMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefrigeratorService_imple implements RefrigeratorService {

	private final RefrigeratorMapper refrigeratorMapper;
	
	@Override
    public List<String> getFridgeIngredients(long userseq) {
        List<String> list = refrigeratorMapper.selectIngredientsByUserseq(userseq);
        return list != null ? list : Collections.emptyList();
    }

    // 기존 냉장고 재료를 비우고 새로 저장하는 과정에서 예외가 나면 기존 데이터까지 날아가는 것을 방지하기 위함
    // @Transactional로 DELETE + INSERT를 한 트랜잭션으로 묶고, LinkedHashSet으로 중복·공백·50자 초과를 사전 정제
    // UQ_TBL_REFRIGERATOR 중복 오류나 NVARCHAR2(50) 초과 오류 없이 안전하게 동기화 저장
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<String> saveFridgeIngredients(long userseq, List<String> ingredients) {
        refrigeratorMapper.deleteIngredientsByUserseq(userseq);

        if (ingredients == null || ingredients.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> uniqueNames = new LinkedHashSet<>();
        for (String raw : ingredients) {
            if (Objects.isNull(raw)) {
                continue;
            }
            String cleaned = raw.trim();
            if (cleaned.isEmpty()) {
                continue;
            }
            if (cleaned.length() > 50) {
                cleaned = cleaned.substring(0, 50);
            }
            uniqueNames.add(cleaned);
        }

        for (String name : uniqueNames) {
            refrigeratorMapper.insertIngredient(userseq, name);
        }

        return new ArrayList<>(uniqueNames);
    }

}
