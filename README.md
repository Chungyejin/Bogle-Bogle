# 보글보글 재료 마을 (Bogle-Bogle)

**냉장고 속 재료를 등록하고, 가진 재료로 만들 수 있는 레시피를 추천받아 사용까지 관리하는 웹 서비스**
---

## 주요 기능
- **재료 관리**: 사용자별 냉장고 재료 추가·조회 (이미 있는 재료는 수량만 합산)
- **레시피 추천**: 선택한 재료를 하나라도 포함하는 레시피 매칭 (OR 조건)
- **레시피 사용**: 재료 부족 여부 검증 후 수량 자동 차감
- **회원 기능**: 회원가입, 폼 로그인, BCrypt 암호화
- **입력 검증**: 0 이하 수량 입력 차단

## 기술 스택
Java 17 · Spring Boot · Spring Security · Spring Data JPA · MySQL · Thymeleaf · AWS EC2

## 구조
Controller(`/api/kitchen/**`) → Service(매칭·차감 로직) → Repository(JPA)  
엔티티: User / Ingredient / Recipe / RecipeIngredient (레시피-재료 N:M)
      
<img width="1211" height="515" alt="image" src="https://github.com/user-attachments/assets/4252784d-6ba7-4445-afbb-6e4cf4e1e1af" />
```mermaid
flowchart TD
    A["📱 1. Frontend<br>(kitchen.html / refrigerator.html)"] -->|"GET /api/kitchen/ingredients<br>POST /api/kitchen/recipes/recommend"| B["🌐 2. Controller<br>(KitchenController)"]
    B -->|"요청 데이터 전달"| C["🧠 3. Service<br>(KitchenService)"]
    C -->|"CRUD & Finder 호출"| D["🗄️ 4. Repository<br>(Ingredient/RecipeRepository)"]
    D -->|"JPA / SQL 실행"| E["🏛️ 5. Entity<br>(Ingredient / Recipe / RecipeIngredient)"]
    E -->|"조회 데이터 반환"| C
    C -->|"최종 처리 결과 반환"| A

    style A fill:#FFF3E0,stroke:#FF9800,stroke-width:2px
    style B fill:#E3F2FD,stroke:#2196F3,stroke-width:2px
    style C fill:#E8F5E9,stroke:#4CAF50,stroke-width:2px
    style D fill:#FFF8E1,stroke:#FFC107,stroke-width:2px
    style E fill:#F3E5F5,stroke:#9C27B0,stroke-width:2px
```

## 문제 해결 경험
| 문제 | 원인 | 해결 |
|---|---|---|
| 레시피 사용 시 다른 사용자 재료가 차감되는 버그 | 차감 로직이 사용자 구분 없이 재료를 조회 | 로그인 사용자 기준으로 조회하도록 수정 |
| DB 접속 정보가 Git에 평문 노출 | application.properties에 직접 작성 | 환경변수로 분리, 비밀번호 변경 |
| EC2 빌드 중 디스크 부족 | 루트 파티션 6.7GB에 캐시 누적 | gradle/apt 캐시 정리 |
| 배포 후 구 테이블·FK 충돌 | 예전 users 테이블과 FK 잔존 | 현재 스키마 기준으로 정리 |

### Database & ORM
*   **Database:** MySQL 
*   **ORM:** Spring Data JPA 
    *   *역할: 레시피-재료 관계형 데이터 저장 및 관리, 다대다(N:M) 매핑 테이블 조인(JOIN) 연산 수행*


## 앱 실행하는 법
1. 환경변수 설정: `DB_PASSWORD` (필수), `DB_URL`·`DB_USERNAME` (선택, 기본값은 로컬 MySQL `bogle_db` / `bogleuser`)
2. 앱 실행 후 http://localhost:8080/ 접속
3. 배포 시 `SPRING_PROFILES_ACTIVE=aws` 와 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` 를 모두 환경변수로 지정
 
## 향후 계획
- 재료가 일부 부족할 때 "무엇이 부족한지" 알려주는 기능
- 화면 UI 개선

### 예외처리
1. 같은 재료를 다시 입력할때, 이미 있는재료에서 수량만 추가하기
2. 0이나 음수를 입력할떄 불가능하다고 뜨기




