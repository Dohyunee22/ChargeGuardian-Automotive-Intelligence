# ChargeGuardian AI — Automotive Intelligence

**Engineering R6 · 공통 Kotlin 엔진 · Mobile / Pleos Lab / Runtime SIL**

[English](README.md) · [아키텍처](#04-시스템-아키텍처) · [검증-결과](#07-검증-결과) · [실행-및-재현](#08-실행-및-재현)

> 오프라인 자동차 소프트웨어 연구용 프로토타입이다. 추천 입력과 결과는 합성 시나리오이며, Pleos Lab은 Pleos를 대상으로 설계한 개발용 앱이지 공식 인증 앱이 아니다. 실제 주행·충전 판단 또는 차량 제어에 사용하지 않는다.

<!-- CG_R6_README_PORTFOLIO_V2 -->
<!-- CG_R6_FINAL -->

## 01. 프로젝트 개요

전기차 에너지 판단 과정에서 배터리 조건, 충전소 관측 정보, 대체 후보와 사용자 검토 상태가 변경되어도 일관된 결과를 제공할 수 있는 소프트웨어 구조를 연구한다. 초기 기술 설계안에서 출발하여 공통 Kotlin 연산 엔진, Android 모바일 앱, 가로형 Pleos Lab, 실제 Kotlin을 호출하는 Runtime SIL로 발전하였다.

핵심은 **추천보다 판단의 무결성**이다. 입력 검증, 명목·스트레스 에너지 모델, 방향성 있는 대체 후보 평가, 제외 사유 표시, 현재 리비전에 한정된 검토를 하나의 처리 구조로 구성한다. 로컬 ACK는 가상의 검토 확인이며 실제 장치 동작 확인이나 차량 명령 전송이 아니다.

| Mobile Android R5 | Pleos Lab R6 | Runtime SIL |
| --- | --- | --- |
| Kotlin/Compose 모바일 연구 앱, 독립적인 읽기 전용 온라인 조회 | Kotlin/Compose 오프라인 연구 앱, 가로·세로 대응, 초기 잠금 | 브라우저와 로컬 HTTP를 통해 실제 Kotlin 엔진 실행 |
| [소스·빌드](mobile-android-v1.0/) | [소스·빌드](pleos-app-r6/) | [소스·실행](engineering-r4/) |

## 02. 설계 원칙과 개발 방법론

Accessible Dial 등 임베디드 인터페이스 개발에서 적용한 설계·검증 방법론을 발전시켰다. 해당 프로젝트의 비공개 소스, 하드웨어 검증 기록이나 공동 개발자의 구현물을 복제하지 않는다.

| 설계 원칙 | 적용 방식 |
| --- | --- |
| 단일 상태 기준 | `RobustEngine`, `ReviewSession`, `MobileR4Input`을 Android와 JVM SIL에서 공유하고, R6는 기존 Gradle core를 참조한다. |
| 요청과 확인 분리 | 리비전에 결합된 Preview·로컬 ACK, 30초 만료, 충돌·이전 상태 거부. 차량 명령은 발생하지 않는다. |
| 명시적 실패 처리 | `PROPOSED`, `DEGRADED`, `BLOCKED` 구분. 누락·오류·오래된 관측값을 정상 입력으로 취급하지 않는다. 엄격한 대체 후보 정책을 기본값으로 둔다. |
| 재현 가능한 개발 | 고정 시나리오, 시드 기반 스트레스 시험, 독립 산술 비교, 호스트·HTTP·브라우저 검증 및 기록. |
| 일관된 사용자 경험 | 절제된 기하학, 수치 중심 정보 계층, Dark/White/High Contrast, 상태 텍스트와 색상 병행. 접근성 개선은 설계 목표이며 사용자 시험으로 입증되지 않았다. |
| 제한 자원과 장애 격리 | 로컬 Origin 정책, HTTP 연결 수와 JVM 작업 수 제한, 타임아웃, 이전 브라우저 요청 취소 및 입력 변경 시 결과 폐기. |
| 기준 구현 보존 | 추가형 개발 브랜치, SHA-256 검증, 빌드·Lint·서명 검사, 검증 범위 분리 및 이력 보존. |

## 03. 수학적 모델과 상태 관리

기존 모델은 배터리 용량, 초기 SoC, 거리, 전비 및 소비량 배율을 사용한다. Robust 계층은 범위가 제한된 합성 스트레스 배율과 대기 에너지 항을 적용한다. 충전소 간 방향성이 있는 가상 경로와 누적 도착 시간을 독립적으로 평가하며, 역방향 경로를 임의로 추정하지 않는다.

거리/전비에 소비량 배율을 적용한 이동 에너지와 대기 전력×대기 시간으로 계산한 대기 에너지를 배터리 용량 기준 SoC로 환산한다. 정확한 범위와 변환 규칙은 `RobustEngine`에 구현되어 있다. 이 모델의 가정은 실제 차량에서 측정한 예측 구간이나 검증된 안전 한계가 아니다.

```mermaid
flowchart TD
    I[합성 입력 검증] --> E[기본 후보 및 에너지 계산]
    E --> S[스트레스 반영]
    S --> F[방향성 대체 후보 / 누적 ETA]
    F --> P{정책 및 데이터 조건}
    P -->|조건 충족| R[PROPOSED]
    P -->|완화 정책| D[DEGRADED: 검토 제한]
    P -->|오류 또는 근거 부족| B[BLOCKED]
    R --> V[리비전 기반 Preview]
    V --> A[로컬 ACK]
    V --> X[변경 / 만료 / 충돌 시 무효화]
    A --> X
```

[연산 엔진](engineering-r4/src/RobustEngine.kt) · [검토 상태 머신](engineering-r4/src/ReviewSession.kt) · [입력 어댑터](engineering-r4/src/MobileR4Input.kt) · [알고리즘 문서](docs/ALGORITHMS.md)

## 04. 시스템 아키텍처

```mermaid
flowchart TB
    M[Mobile Android R5 / Compose] --> A[MobileR4Input]
    P[Pleos Lab R6 / Compose] --> B[Bench: 실험 잠금 / 생명주기]
    B --> A
    W[Runtime SIL 브라우저] --> H[Loopback HTTP / 제한된 JVM]
    H --> C[LabCli]
    C --> A
    subgraph K[공통 Kotlin 도메인]
        A --> F[MockProvider / 합성 시나리오]
        F --> R[RobustEngine + 기본 Engine]
        R --> S[ReviewSession]
    end
    S --> M
    S --> B
    S --> C
    C --> H
    H --> W
    M -. 별도 읽기 전용 조회 .-> O[공개 충전소 및 날씨 조회]
    T[호스트 / HTTP / UI 검증] -. 회귀 시험 .-> K
```

모바일 온라인 조회는 합성 추천 경로와 분리된다. SIL은 요청별로 검토 시퀀스를 실행하여 이력을 반환하며 지속적인 원격 세션을 제공하지 않는다. Pleos Lab에는 네트워크 권한, 실차 데이터 수신 및 경로 전송이 포함되지 않는다. 실험 시작 스위치는 실제 정차 감지 장치가 아니다.

| 계층 | 구현 및 경로 |
| --- | --- |
| 공통 도메인 | [`mobile-android-v1.0/core`](mobile-android-v1.0/core/) + [`engineering-r4/src`](engineering-r4/src/) |
| 모바일 앱 | [`mobile-android-v1.0/app`](mobile-android-v1.0/app/) |
| Pleos 연구 앱 | [`pleos-app-r6/app`](pleos-app-r6/app/) |
| Runtime SIL | [`engineering-r4/lab`](engineering-r4/lab/) — Python HTTP, HTML/CSS/JS, Kotlin/JVM |
| 검증 | [`engineering-r4/tests`](engineering-r4/tests/) · [`pleos-app-r6/tests`](pleos-app-r6/tests/) |
| 개발 환경 | JDK 17, Gradle 9.3.1, AGP 9.1.1, Kotlin Compose 2.2.10, compile SDK 37.0. R6 target SDK 34 / min SDK 28. 호스트 CLI는 별도 JDK 21 / Kotlin JVM 2.5.0 환경에서 검증. |

## 05. 사용자 경험 및 디자인 정체성

바우하우스에서 착안한 절제된 시각 요소와 수치 중심의 정보 구조를 적용하였다. 플랫폼마다 동일한 상태 의미를 유지하면서 화면 특성에 맞게 레이아웃을 분리한다.

| 기능 | 구현 범위 |
| --- | --- |
| 입력 | SoC, 용량, 전비, 예비량, 소비 배율, 커넥터, 장애 시나리오 및 스트레스 조건 |
| 결과 | 명목·스트레스 SoC, 주·대체 가상 후보, 제외 근거, 검토 상태 |
| 검토 | Preview, 로컬 ACK, 결과 무효화 및 만료. 실제 차량 명령 없음 |
| Pleos Lab | 760 dp 이상 2열 배치, 좁은 화면 2탭, 주요 버튼 56 dp, 실험 잠금 및 백그라운드/재생성 시 검토 초기화 |
| SIL | 시나리오 프리셋, 에너지 바, 이력 JSON 내보내기, 이전 요청 취소, 반응형 레이아웃 및 테마 |

[Runtime SIL](engineering-r4/README.md) · [Pleos Lab 검증 기준](pleos-app-r6/validation/ACCEPTANCE.md) · [이전 정적 데모](browser-demo/README.md) (사전 계산된 결과이며 Runtime SIL과 구분)

## 06. 통합 및 트러블슈팅

| 문제 | 설계·개선 | 검증 범위 |
| --- | --- | --- |
| 플랫폼별 연산 구현 분리 | 공통 코어 및 입력 어댑터 참조 | 호스트 결과 대조, Android 컴파일 |
| 오래되거나 충돌하는 상태 | 불변 스냅샷, 리비전, 검토 만료, 입력 무효화 | 경계값·브라우저 시험 |
| 로컬 웹 접근 거부 | 최상위 문서 탐색 허용, API/Origin 제한 유지 | HTTP·Chromium 시험 |
| JVM 작업 중첩 | 연결 및 엔진 실행 수 제한, 요청 타임아웃 | 소스 및 제한된 시험; ECU 지연 측정 아님 |
| Android SDK 누락 | Command-line Tools 설치 및 `platforms;android-37.0` 탐색 | Mac 빌드 기록 |
| Gradle 9 테스트 탐색 실패 | 실행형 Kotlin 검사 의존성 연결, 빈 JUnit 탐색 설정을 해당 모듈에 한정 | 코어 검사·Lint·APK 빌드 성공 |
| Pleos 통합 위험 | 기존 코어를 참조하는 추가형 R6 프로젝트, 벤더 SDK 미포함 | 호스트 및 일반 Android 빌드; 공식 호환성 미입증 |

[설계 의사결정](engineering-r4/docs/ENGINEERING_RECORD.md) · [R5 통합 ADR](engineering-r4/docs/INTEGRATION_R5.md) · [요구사항 추적성](engineering-r4/docs/TRACEABILITY.md)

## 07. 검증 결과

최종 자동화 이전에 확인한 로컬 검증 결과(2026-12-09):

| 검증 항목 | 기록된 결과 | 시험 범위 |
| --- | ---: | --- |
| 공통 코어·모바일·r4·r5·R6 Lab | **103/103 그룹 PASS** | 실행형 Kotlin 호스트 시험 (60+13+16+5+9) |
| HTTP 통합 | **8/8 PASS** | 로컬 Runtime SIL |
| 고정 비교 / 시드 스트레스 | 1,212 / 20,000건 | 합성 입력, 실제 주행 사례 아님 |
| 입력 결과 대조 | 4,848조합 | 이벤트 12×플러그 4×정수 SoC 101; 공통 코드 일관성, 독립 예측 정확도 아님 |
| Mobile R5 빌드·Lint·Debug 서명 | PASS | Mac 로컬 빌드 63초 |
| Pleos Lab R6 빌드·Lint·Debug 서명 | PASS | Mac 로컬 빌드 28초 |
| Chromium SIL 자동 검증 | PASS | R5 macOS: 실제 Kotlin 호출, ACK 이력, 무효화, 만료, 장애, 테마, 모바일 화면 |

### 최종 로컬 실행 결과

| 검증 | 상태 |
| --- | --- |
| 호스트 및 Chromium | PASS |
| Mobile R5 빌드 | PASS |
| Pleos Lab R6 빌드 | PASS |
| 제한된 SIL 반복 시험 | PASS |
| 일반 Android 에뮬레이터 부팅 | PASS |
| Mobile R5 초기 실행 | PASS |
| Mobile R5 UI 결과 대조 | PASS |
| Mobile R5 로컬 ACK | PASS |
| Mobile R5 만료 | PASS |
| Mobile R5 프로세스 확인 | PASS |
| Pleos Lab R6 초기 실행 | PASS |
| Pleos Lab R6 UI 결과 대조 | PASS |
| Pleos Lab R6 로컬 ACK | PASS |
| Pleos Lab R6 만료 | PASS |
| Pleos Lab R6 백그라운드 재잠금 | PASS |
| Pleos Lab R6 프로세스 확인 | PASS |
| 공식 Pleos 환경 | NOT TESTED |
| 전체 수동 UI / 장시간 내구성 | NOT TESTED |

[최종 로컬 검증 기록](pleos-app-r6/validation/FINAL_LOCAL_VERIFICATION.md) · [R6 호스트 결과](pleos-app-r6/validation/HOST_RESULTS.txt) · [R5 Android 빌드](engineering-r4/validation/ANDROID_R5_BUILD_20261209.md) · [R5 브라우저 시험](engineering-r4/validation/BROWSER_R5_MACOS_20261209.md) · [R5 CI](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48277884869)

최종 기록은 실제 스크립트 결과를 반영한다. APK 해시, 제한된 SIL 응답 시간, 에뮬레이터 결과는 관측된 경우에만 기록한다. 빌드 성공과 앱 조작 성공은 다르며 일반 Android 에뮬레이터 검증은 Pleos 공식 호환성 검증이 아니다. 장시간 내구성, 실제 차량 성능, 사용자 접근성 시험, 기능 안전성, 실시간 충전소 가용성 및 학습 모델 정확도를 입증하지 않는다.


### 원격 CI 환경 구성

초기 R6 원격 빌드는 호스트·브라우저 단계 이후 SDK 준비 단계에서 `sdkmanager: command not found` (종료 코드 127)로 실패했다. 수정된 워크플로는 버전이 지정된 Google Linux 명령줄 도구를 설치하고 SHA-256을 검증하며, 독립 SDK 경로와 필수 패키지를 확인한 뒤 두 Android 앱을 빌드한다. 설정 수정 자체는 원격 CI 성공을 의미하지 않는다. [초기 실패 기록](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/runs/48284798900) · [현재 R6 워크플로 결과](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions/workflows/chargeguardian-final-r6.yml?query=branch%3Aengineering%2Fr6-pleos-lab-20261209).

## 08. 실행 및 재현

전체 저장소와 JDK 17, 지정 Gradle, Android SDK 환경이 필요하다. 호스트/SIL은 Kotlin CLI 및 Python 3을 사용하고 브라우저 시험은 Playwright/Chromium이 필요하다. 두 앱은 같은 core를 참조하므로 순차 빌드한다.

```bash
# 저장소 루트 — 호스트 및 HTTP 회귀 검증
bash pleos-app-r6/scripts/check.sh

# 선택: 실제 브라우저 자동 검증 (Playwright/Chromium 설치 필요)
CG_BROWSER_TEST=1 bash pleos-app-r6/scripts/check.sh

# 로컬 SIL 실행 — 출력된 loopback 주소를 브라우저에서 열기
bash engineering-r4/scripts/run-lab.sh 8766
```

```bash
# 지정된 Gradle이 PATH에 있는 환경에서 저장소 루트 기준
(cd mobile-android-v1.0 && gradle --no-daemon :core:check :app:lintDebug :app:assembleDebug)
(cd pleos-app-r6 && gradle --no-daemon :core:check :app:lintDebug :app:assembleDebug)
```

[제한 반복 시험](pleos-app-r6/scripts/endurance.py) · [R6 호스트 CI](.github/workflows/chargeguardian-r6-lab.yml) · [최종 빌드/브라우저 CI](.github/workflows/chargeguardian-final-r6.yml) (구성 자체가 성공 결과를 의미하지 않음; [Actions](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/actions)에서 확인). 개발용 에뮬레이터에서만 사용한다.

## 09. 개발 이력

| 단계 | 주요 내용 |
| --- | --- |
| 초기 설계 | [요구사항](docs/REQUIREMENTS.md) · [아키텍처](docs/ARCHITECTURE.md) · [데이터 설계](docs/DATA_ENGINEERING.md) · [AI 연구 계획](docs/AI_MODEL.md) |
| Audited v0.3.1 | [초기 네이티브 구현 및 검증](pleos-app-v0.3.1/) |
| Resilience / Assurance / Portfolio R3 | [Resilience](pleos-resilience-lab/) · [Assurance R2](pleos-assurance-lab-r2/) · [Portfolio R3](pleos-portfolio-r3/) |
| R4 | 스트레스 대체 후보 평가, 리비전 기반 검토, 실제 Kotlin Runtime SIL |
| R5 | Android 통합, 공통 입력 규약, Runtime SIL 개선 및 로컬 빌드·브라우저 증빙 |
| R6 | 기존 엔진을 공유하는 Pleos 연구 앱, 실험 잠금과 생명주기 관리, 최종 검증 기록 |

[이전 README 전체 (R5 기준 커밋)](https://github.com/Dohyunee22/ChargeGuardian-Automotive-Intelligence/blob/67d72d7/README.md) · [기존 변경 이력](CHANGELOG.md) · [기여 범위](CONTRIBUTIONS.md)

## 10. 연구 및 배포 범위

독립 연구 프로젝트로 OEM 공식 제품이 아니다. 초기 예측 AI 및 차량 연동은 연구 계획이며 R6 공통 엔진의 학습 모델 구현 또는 성능으로 주장하지 않는다. 공식 Pleos SDK, 전용 에뮬레이터, 플랫폼 제한, 앱 배포 승인 및 실차 검증은 별도의 미검증 범위다. Pleos Lab에는 실제 차량 텔레메트리나 차량 제어 기능이 없다. SIL은 loopback 전용으로 유지한다. 최종 자동화는 R6 개발 브랜치에 소스와 정리된 검증 기록만 반영하며, 기본 브랜치 병합·강제 Push·공개 Debug APK 배포는 수행하지 않는다.
