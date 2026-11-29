# ☕ Java Projects

Java 동아리용 미니 프로젝트 모음입니다.

---

## 🎱 Mini Lotto Generator

Java 배열을 활용한 간단한 로또 번호 생성기입니다.

- 1~45 사이의 숫자 6개 생성
- 중복 번호 방지
- 오름차순 정렬

### Result

```text
Lotto Numbers
[5, 7, 25, 31, 38, 41]
```

---

## 🧪 Magic Potion Lab

Getter / Setter를 활용한 마법 포션 안정성 테스트 프로그램입니다.

- 포션의 온도, 마나, 독성 상태 관리
- Getter / Setter를 이용한 값 접근 및 변경
- 마법 에너지 주입 후 상태 변화
- 상태에 따라 안정성 판정

### Result

```text
+--------------------------------+
|         POTION STATUS          |
+--------------------------------+
| Name         : Moon Elixir     |
| Temperature  : 75              |
| Mana         : 80              |
| Toxicity     : 25              |
| Status       : STABLE          |
+--------------------------------+
```
---

## 🦩 Flamingo Balance Game  

#### 실행링크 https://seeun-jang.github.io/Java-Projects/

Java Swing을 활용한 플라밍고 균형 유지 게임입니다.

- A / D 키를 이용한 좌우 균형 조절
- 랜덤 바람 방향과 세기 적용
- 실시간 균형 게이지 표시
- 생존 시간 점수 기록
- 균형을 잃으면 Game Over
- R 키를 이용한 게임 재시작

### Controls

```text
A : Move Left
D : Move Right
R : Restart
```

---

## 🧑‍🏫 Professor Is Coming! — 교수님이 오셨다!

[📁 소스 코드 보기](./ProfessorIsComingGame/src/ProfessorIsComingMain.java)

Java Swing으로 제작한 **교실 잠입형 미니게임**입니다. 교수님이 칠판을 보는 동안 교실을 돌아다니며 간식을 모으고, 교수님이 뒤돌아보면 재빨리 공부하는 척해야 합니다.

- WASD / 방향키로 학생 캐릭터 이동
- 랜덤 위치에 등장하는 간식 수집
- 교수님의 **칠판 보기 → 경고 → 감시** 상태 변화
- SPACE 키를 누르고 있으면 책을 펼쳐 적발 회피 (이동 불가)
- 제한시간 **75초**, 적발 허용 **2회** (3회 적발 시 게임 오버)
- 간식 **8개**를 모으면 미션 성공
- 실시간 간식 개수·적발 횟수·남은 시간 표시 및 재시작 기능

### Controls

```text
W / A / S / D  : 이동
방향키         : 이동
SPACE          : 공부하는 척하기 (길게 누르기)
R              : 다시 시작
```

### Tech Stack

- **Java 21 / Java Swing** — GUI 및 게임 창
- **Graphics2D** — 교실, 캐릭터, 아이템 등 직접 그리기
- **Swing Timer** — 게임 루프 및 화면 갱신
- **Key Bindings** — 키보드 입력 처리
- **Random / 조건문** — 간식 위치, 감시 패턴, 충돌·승패 판정

### Gameplay Video

[![교수님이 오셨다! | Java Swing Gameplay Demo](https://img.youtube.com/vi/2ojcKkbWD6Y/hqdefault.jpg)](https://youtu.be/2ojcKkbWD6Y)

▶️ **[YouTube에서 게임 시연 영상 보기](https://youtu.be/2ojcKkbWD6Y)**

### What I Learned

키보드 이벤트와 타이머를 사용해 캐릭터를 움직이고 게임 상태를 갱신하는 방법을 익혔습니다. 점수·제한시간·적발 조건을 연결하면서 기능 구현뿐 아니라 **플레이어에게 규칙을 직관적으로 전달하는 UI와 난이도 설계**도 중요하다는 점을 배웠습니다.
