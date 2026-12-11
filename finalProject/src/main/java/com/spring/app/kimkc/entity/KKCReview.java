package com.spring.app.kimkc.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tbl_recipe_review")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class KKCReview {

    @Id
    @Column(name = "reviewseq")
    private Long reviewseq;

    @Column(name = "fk_recipeseq", nullable = false) 
    private Long fk_recipeseq;

    @Column(name = "review_rating", nullable = false)
    private Integer review_rating;
}