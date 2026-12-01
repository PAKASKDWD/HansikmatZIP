package com.spring.app.recipe.kimkc.model;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.spring.app.classify.kimkc.domain.CookOrderDTO;
import com.spring.app.classify.kimkc.domain.FinishedImageDTO;

@Mapper
public interface RecipesDAO {

	// 레시피 완성사진 갖고오기
	List<FinishedImageDTO> getFinishedImgList(String eventseq);

	// 레시피 요리순서 갖고오기
	List<CookOrderDTO> getCookOrderList(String eventseq);

}
