package com.spring.app.kimkc.entity;

import com.spring.app.recipe.kimkc.domain.RecipeTagDTO;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tbl_recipe_tag")
@IdClass(RecipeTagDTO.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RecipeTag {

    @Id
    @Column(name = "tag_name", length = 20, nullable = false)
    private String tag_name;

    @Id
    @Column(name = "fk_recipeseq", nullable = false)
    private Long fk_recipeseq;
}
