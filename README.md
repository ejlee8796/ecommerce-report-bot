# E-Commerce Bot

## 목적

이커머스 사이트에서 수집한 판매 데이터를 일별로 집계하여 텔레그램 봇으로 리포트를 발송하는 배치 프로그램의 데모입니다.

담당자가 매일 여러 사이트의 판매 현황을 직접 확인하는 번거로움을 줄이고, 텔레그램으로 한눈에 볼 수 있도록 자동화하는 것이 목적입니다. 동일한 목적으로 활용할 경우 본 프로젝트를 기반으로 사용하면 편리합니다.

배치는 수동으로 직접 실행하거나, 크론탭(crontab)으로 스케줄을 등록하여 자동 실행할 수 있습니다.

**크론탭 예시 (매일 오전 9시 실행):**
```bash
0 9 * * * java -jar /path/to/bot.jar <serviceId>
```

## 실행 방법

```bash
java -jar bot.jar <serviceId>
```

**예시:**
```bash
java -jar bot.jar 5
```

## 설정

실행 전 아래 파일들의 플레이스홀더를 실제 값으로 교체해야 합니다.

### 1. DB 접속 정보 — `src/main/resources/application.yml`

`{host}`, `{database}`, `{username}`, `{password}` 를 실제 환경에 맞게 변경하세요.

### 2. 텔레그램 설정 — `src/main/java/com/company/bi/bot/ecommerce/ECommerceStarter.java`

- `{token}` : 텔레그램 봇 토큰으로 변경 ([@BotFather](https://t.me/BotFather) 에서 발급)
- `{chatId}` : 메시지를 수신할 채팅 ID로 변경

## 기준일 설정

데이터는 실시간으로 수집되기 때문에 당일 데이터는 수집이 완료되지 않은 상태일 수 있습니다. 완전한 일별 통계 리포트를 얻으려면 수집이 완료된 며칠 전 날짜를 기준으로 조회해야 합니다.

기준일은 `ECommerceStarter.java`의 `minusDays(N)` 값으로 조정할 수 있습니다. 기본값은 `2` (2일 전)입니다.

```java
// 예: 3일 전 기준으로 조회하려면
LocalDateTime.now().minusDays(3)
```

## 수신 메시지 구성

배치 실행 시 텔레그램으로 총 4개의 메시지를 수신합니다.

| # | 종류 | 형태 | 설명 |
|---|------|------|------|
| 1 | ECOMMERCE | 텍스트 | 전체 사이트 일별 판매 건수 및 금액 집계 |
| 2 | ECOMMERCE SERVICE | 텍스트 | 특정 서비스(serviceId) 기준 집계 |
| 3 | ECOMMERCE SITE | 텍스트 | SITE 테이블 JOIN 기준 집계 |
| 4 | ECOMMERCE PRICE | 엑셀 파일 | 전체 사이트 일별 판매 건수, 금액, 가격 집계 |

### 텍스트 메시지 예시

```
ECOMMERCE | DATE : 20260316 | TOTAL COUNT : 1500
SITE : 쿠팡 | CNT : 300 | SELL AMOUNT : 1500000
SITE : g마켓 | CNT : 200 | SELL AMOUNT : 980000
SITE : 11st | CNT : 150 | SELL AMOUNT : 720000
```

### 엑셀 파일 예시

파일명: `ecommerce_20260316.xlsx`

| DATE | SITE | CNT | SELL AMOUNT | SELL PRICE |
|------|------|-----|-------------|------------|
| 20260316 | 쿠팡 | 300 | 1500000 | 5000 |
| 20260316 | g마켓 | 200 | 980000 | 4900 |
| 20260316 | 11st | 150 | 720000 | 4800 |

## 테이블 정의

### SITE

수집 대상 사이트 목록. `Site` enum과 동기화되어 있습니다.

```sql
CREATE TABLE SITE (
    ID   INT         PRIMARY KEY,
    NAME VARCHAR(50) NOT NULL,
    URL  VARCHAR(100) NOT NULL
);
```

| ID | NAME | URL |
|----|------|-----|
| 1  | 11st | 11st.co.kr |
| 2  | ak몰 | akmall.com |
| 3  | 옥션 | auction.co.kr |
| 4  | cj | cjmall.com |
| 5  | 쿠팡 | coupang.com |
| 6  | g마켓 | gmarket.co.kr |
| 7  | H몰 | hyundaihmall.com |
| 8  | 인터파크 | interpark.com |
| 9  | 롯데 | lotte.com |
| 10 | 롯데몰 | lotteimall.com |
| 11 | 롯데온 | lotteon.com |
| 12 | 네이버스토어 | naverstore.com |
| 13 | ssg | ssg.com |

### SERVICE

수집 서비스 단위. `serviceId` 인자로 전달하는 값이 이 테이블의 ID입니다.

```sql
CREATE TABLE SERVICE (
    ID   INT          PRIMARY KEY,
    NAME VARCHAR(100) NOT NULL
);
```

**예시 데이터:**

| ID | NAME |
|----|------|
| 5  | ECOMMERCE |

### DAILY_REPORT

사이트별 일별 수집 데이터.

```sql
CREATE TABLE DAILY_REPORT (
    ID          BIGINT  PRIMARY KEY AUTO_INCREMENT,
    COLLECT_DAY VARCHAR(8)     NOT NULL,  -- yyyyMMdd
    COLLECT_SITE VARCHAR(255)  NOT NULL,
    SELL_AMOUNT  DECIMAL(15,2) NOT NULL,
    SELL_PRICE   DECIMAL(15,2),
    SERVICE_ID   INT           NOT NULL,  -- FK → SERVICE.ID
    SITE_ID      INT,                     -- FK → SITE.ID
    FOREIGN KEY (SERVICE_ID) REFERENCES SERVICE(ID),
    FOREIGN KEY (SITE_ID)    REFERENCES SITE(ID)
);
```
