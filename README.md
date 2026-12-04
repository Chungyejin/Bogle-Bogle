# 보글보글 재료 마을 (Bogle-Bogle)
-> 다음으로 할것 : 프론트 이쁘게 만들기 백엔드 기능 추가하기 ( 하나가없으면 부족하다고 알려주는 시스템 등 디벨롭하기)

**사용자가 선택한 식재료를 기반으로 최적의 레시피를 매칭해주는 백엔드 서비스**
---
##  Tech Stack (기술 스택)

###  Front-end (Client)
*    **Language:** HTML, CSS
    

###  Back-end (Server)
*   **Framework:** Spring Boot 
*   **Language:** Java 17
      
①  Controller (요청 창구): `/api/kitchen/**` 엔드포인트로 재료 추가·조회, 레시피 추천(POST /recipes/recommend), 레시피 사용(POST /recipes/{id}/use), 레시피 등록을 처리합니다. 로그인한 사용자 기준으로 동작합니다.

②  Service (비즈니스 로직): 사용자별 냉장고 재료 관리, 선택 재료 기반 레시피 매칭(OR 조건), 재료 부족 검증 후 수량 차감을 처리합니다.

③  Repository & Domain: Spring Data JPA로 User / Ingredient / Recipe / RecipeIngredient 엔티티를 조회·저장합니다.

④  Security: Spring Security 폼 로그인, BCrypt 비밀번호 암호화, 회원가입(/join)을 제공합니다.

### Database & ORM
*   **Database:** MySQL 
*   **ORM:** Spring Data JPA 
    *   *역할: 레시피-재료 관계형 데이터 저장 및 관리, 다대다(N:M) 매핑 테이블 조인(JOIN) 연산 수행*


## 앱 실행하는 법
1. 환경변수 설정: `DB_PASSWORD` (필수), `DB_URL`·`DB_USERNAME` (선택, 기본값은 로컬 MySQL `bogle_db` / `bogleuser`)
2. 앱 실행 후 http://localhost:8080/ 접속
3. 배포 시 `SPRING_PROFILES_ACTIVE=aws` 와 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` 를 모두 환경변수로 지정
 
##  전체 시스템 상호작용 흐름 (System Architecture & Flow)

사용자가 앱에서 재료를 선택하고 결과를 보기까지의 전체 흐름은 다음과 같이 상호작용합니다.

## 초기 ERD 시스템
<img width="1211" height="515" alt="image" src="https://github.com/user-attachments/assets/4252784d-6ba7-4445-afbb-6e4cf4e1e1af" />

### 예외처리
1. 같은 재료를 다시 입력할때, 이미 있는재료에서 수량만 추가하기
2. 0이나 음수를 입력할떄 불가능하다고 뜨기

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


