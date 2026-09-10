package com.bogle.ingredientvillage.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

// @Entity: 이 클래스가 데이터베이스의 테이블과 1:1로 매핑되는 객체임을 스프링에 알립니다.
@Entity
public class Ingredient {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User owner;

    public Ingredient() {
        // JPA/Jackson이 사용하는 기본 생성자 (필수)
    }

    public Ingredient(String name, int quantity) {
        this.name = name;
        this.quantity = quantity;
    }


    // --- Getter / Setter (데이터를 읽고 수정하기 위한 메서드들) ---

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }


    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
}