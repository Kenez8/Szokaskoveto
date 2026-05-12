# HabitTracker – Részletes technikai specifikáció

> Ez a dokumentum a Claude Code számára készült. A projekt gyökerébe kell helyezni `SPEC.md` néven.

---

## 1. Projekt áttekintés

**Név:** HabitTracker  
**Nyelv:** Java 17+  
**Build:** Eclipse projekt (standard Java project, JUnit 5 a classpath-on)  
**UI:** Konzolos (Scanner-alapú menürendszer)  
**Felhasználók száma:** 1 (egyfelhasználós)  
**Perzisztencia:** Java szerializálás (ObjectOutputStream / ObjectInputStream)

A program egy szokáskövető (habit tracker) alkalmazás, amellyel a felhasználó napi és heti rendszerességű pozitív vagy negatív szokásokat vehet fel, naponta bejelölheti teljesítésüket, és statisztikákat tekinthet meg (streak, teljesítési arány). A heti szokások konkrét napokhoz vannak kötve. Az alkalmazás naptár nézetben is megjeleníti egy-egy szokás teljesítési történetét.

---

## 2. Kötelező követelmények lefedése

| Követelmény | Megoldás |
|---|---|
| Gyűjtemény keretrendszer | `ArrayList<Habit>` a szokások tárolására, `HashMap<LocalDate, Boolean>` a check-in history-hoz, `EnumSet<DayOfWeek>` a heti napoknál |
| Fájlba írás / olvasás (standard I/O) | Java szerializálás – minden Serializable osztály, mentés/betöltés `ObjectOutputStream` / `ObjectInputStream` segítségével |
| JUnit tesztelés (3 osztály, 10+ metódus) | Lásd 8. fejezet – `HabitTest`, `StatisticsServiceTest`, `HabitManagerTest` |

---

## 3. Osztályok és felelősségek

### 3.1 Adatmodell

#### `Habit` (absztrakt osztály, implements Serializable)
A szokások közös ősosztálya.

**Mezők:**
- `String name` – a szokás neve
- `HabitType type` – pozitív vagy negatív (enum)
- `String note` – opcionális megjegyzés (lehet null/üres)
- `HashMap<LocalDate, Boolean> checkInHistory` – dátum → teljesítve-e
- `LocalDate createdDate` – létrehozás dátuma

**Metódusok:**
- `void checkIn(LocalDate date)` – adott napra bejelöli a teljesítést (true)
- `void uncheckIn(LocalDate date)` – visszavonja a bejelölést (eltávolítja a bejegyzést)
- `boolean isCheckedIn(LocalDate date)` – lekérdezi, hogy az adott napon teljesítve van-e
- `abstract boolean isScheduledFor(LocalDate date)` – az adott napon kell-e teljesíteni (alosztály dönti el)
- `int getCurrentStreak(LocalDate today)` – aktuális streak számítása (pozitívnál: egymást követő teljesített napok; negatívnál: egymást követő NEM teljesített napok, visszafelé a mai naptól)
- `double getCompletionRate(LocalDate from, LocalDate to)` – teljesítési arány az adott időszakban (teljesített / ütemezett napok száma)
- `String getName()`, `HabitType getType()`, `String getNote()`, `void setName(String)`, `void setType(HabitType)`, `void setNote(String)` – getterek/setterek

#### `DailyHabit extends Habit`
Napi szokás – minden nap ütemezett.

**Metódusok:**
- `boolean isScheduledFor(LocalDate date)` – mindig `true`-t ad vissza (ha a dátum >= createdDate)

#### `WeeklyHabit extends Habit`
Heti szokás – csak megadott napokon ütemezett.

**Mezők:**
- `EnumSet<DayOfWeek> scheduledDays` – mely napokon kell teljesíteni (pl. MONDAY, WEDNESDAY, FRIDAY)

**Metódusok:**
- `boolean isScheduledFor(LocalDate date)` – `true` ha a dátum napja benne van a `scheduledDays`-ben (és dátum >= createdDate)
- `EnumSet<DayOfWeek> getScheduledDays()`, `void setScheduledDays(EnumSet<DayOfWeek>)` – getter/setter

#### `HabitType` (enum)
```java
public enum HabitType {
    POSITIVE,  // kialakítandó szokás (pl. futás)
    NEGATIVE   // elhagyandó szokás (pl. dohányzás)
}
```

### 3.2 Felhasználói profil

#### `UserProfile` (implements Serializable)
Első indításkor bekért adatok tárolása.

**Mezők:**
- `String userName` – felhasználó neve
- `String goal` – általános cél (pl. "egészségesebb életmód")

**Metódusok:**
- getterek/setterek
- `boolean isInitialized()` – kitöltve van-e már (userName nem null/üres)

### 3.3 Üzleti logika

#### `HabitManager`
A szokások gyűjteményét kezeli. Ez a központi szolgáltatás.

**Mezők:**
- `ArrayList<Habit> habits` – az összes szokás listája

**Metódusok:**
- `void addHabit(Habit habit)` – új szokás hozzáadása
- `void removeHabit(int index)` – szokás törlése index alapján (history-val együtt)
- `Habit getHabit(int index)` – szokás lekérdezése index alapján
- `ArrayList<Habit> getAllHabits()` – összes szokás visszaadása
- `ArrayList<Habit> getTodayHabits(LocalDate today)` – csak a mai napra ütemezett szokások
- `int getHabitCount()` – szokások száma
- `boolean isEmpty()` – van-e egyáltalán szokás felvéve

#### `StatisticsService`
Statisztikák számítása. Nem tárol állapotot, a Habit objektumokon dolgozik.

**Metódusok (mind statikus):**
- `static int getCurrentStreak(Habit habit, LocalDate today)` – delegál a `Habit.getCurrentStreak()`-re, de itt van az üzleti logika wrapper
- `static double getCompletionRate(Habit habit, int days, LocalDate today)` – utolsó N nap teljesítési aránya
- `static double getOverallCompletionRate(Habit habit, LocalDate today)` – teljes időszak teljesítési aránya (createdDate-tól)
- `static String formatPercentage(double rate)` – arány formázása százalékká (pl. 0.75 → "75%")
- `static String getStreakEmoji(int streak)` – streak értékéhez motivációs szimbólum (pl. 🔥 ha > 7)

### 3.4 Naptár nézet

#### `CalendarView`
Egy szokás havi naptár nézetének generálása konzolra.

**Metódusok (mind statikus):**
- `static String renderMonth(Habit habit, int year, int month)` – adott hónap naptárának szöveges renderelése
- `static String renderCurrentMonth(Habit habit)` – aktuális hónap renderelése (kényelmi metódus)

**Kimenet formátum:**
```
=== 2026 Május ===
Hé   Ke   Sze  Csü  Pé   Szo  Vas
                1    2    3    4
                [✓]  [ ]  [✓]  [-]
 5    6    7    8    9   10   11
[✓]  [ ]  [✓]  [✓]  [ ]  [-]  [-]
12   13   14   15   16   17   18
```
- `[✓]` = teljesítve
- `[ ]` = ütemezett de nem teljesítve
- `[-]` = nem ütemezett nap (pl. heti szokásnál hétvége)
- Jövőbeli napok üresen maradnak

### 3.5 Perzisztencia

#### `DataManager`
Fájlba mentés és betöltés szerializálással.

**Mezők:**
- `static final String DATA_DIR` = `"data/"` – az adatfájlok mappája
- `static final String HABITS_FILE` = `"data/habits.dat"` – szokások fájl
- `static final String PROFILE_FILE` = `"data/profile.dat"` – profil fájl

**Metódusok (mind statikus):**
- `static void saveHabits(ArrayList<Habit> habits)` – szokáslista szerializálása fájlba
- `static ArrayList<Habit> loadHabits()` – szokáslista betöltése fájlból (ha nem létezik, üres listát ad vissza)
- `static void saveProfile(UserProfile profile)` – profil mentése
- `static UserProfile loadProfile()` – profil betöltése (ha nem létezik, null-t ad vissza)
- `static void ensureDataDirectory()` – `data/` mappa létrehozása ha nem létezik

### 3.6 Felhasználói felület

#### `ConsoleUI`
A konzolos menürendszer és felhasználói interakció.

**Mezők:**
- `Scanner scanner` – bemenet olvasáshoz
- `HabitManager habitManager` – szokások kezelője
- `UserProfile profile` – felhasználói profil

**Metódusok:**
- `void start()` – alkalmazás indítása (betöltés, első indítás ellenőrzés, főmenü indítás)
- `void firstRunSetup()` – első indítás: név és cél bekérése
- `void mainMenu()` – főmenü megjelenítése és választás kezelése (ciklus amíg ki nem lép)
- `void todayView()` – mai nap nézet: az összes ma ütemezett szokás listája, check-in lehetőség
- `void habitManagement()` – szokások kezelése almenü (hozzáadás, szerkesztés, törlés, listázás)
- `void addHabit()` – új szokás felvétele (interaktív: név, típus, napi/heti, ha heti: napok kiválasztása, megjegyzés)
- `void editHabit()` – meglévő szokás szerkesztése (minden mező módosítható)
- `void deleteHabit()` – szokás törlése megerősítéssel
- `void statisticsView()` – statisztikák menü: szokások listázása, kiválasztás, majd streak/arányok + naptár nézet egyszerre megjelenítve
- `void calendarView(Habit habit)` – naptár nézet renderelése, lapozás (e/k)
- `void saveData()` – explicit mentés
- `void exitApp()` – kilépés (auto-mentés + megerősítés)

#### `Main`
A belépési pont.

**Metódusok:**
- `static void main(String[] args)` – ConsoleUI példányosítása és `start()` hívás

---

## 4. Menüstruktúra

```
[Első indítás – ha nincs profile.dat]
  → Név bekérése
  → Cél bekérése
  → Mentés → Főmenü

[Főmenü]
  1. Mai nap
  2. Statisztikák
  3. Szokások kezelése
  4. Mentés
  0. Kilépés

[1. Mai nap]
  Listázza a mai napra ütemezett szokásokat sorszámmal:
    1. [ ] Futás (napi, pozitív)
    2. [✓] Olvasás (napi, pozitív)
    3. [ ] Dohányzás (napi, negatív)
  Szokás sorszámának megadásával toggle-öli a check-in-t.
  0 = vissza a főmenübe.

[2. Statisztikák]
  Listázza az összes szokást sorszámmal:
    1. Futás (napi, pozitív)
    2. Olvasás (napi, pozitív)
    3. Edzés (heti: Hé,Sze,Pé, pozitív)
  → Szokás kiválasztása sorszámmal
  0. Vissza

  [Kiválasztás után – mindent egyszerre kiír:]
    - Aktuális streak: X nap 🔥
    - Teljesítési arány (7 nap): XX%
    - Teljesítési arány (30 nap): XX%
    - Teljesítési arány (összesített): XX%

    === 2026 Május ===
    Hé   Ke   Sze  Csü  Pé   Szo  Vas
    ...

    (e = előző hónap, k = következő hónap, 0 = vissza)

[3. Szokások kezelése]
  1. Új szokás felvétele
  2. Szokás szerkesztése
  3. Szokás törlése
  4. Összes szokás listázása
  0. Vissza

[3.1 Új szokás felvétele]
  → Név megadása
  → Típus: 1=Pozitív, 2=Negatív
  → Frekvencia: 1=Napi, 2=Heti
  → (Ha heti) Napok kiválasztása: 1=Hé, 2=Ke, 3=Sze, 4=Csü, 5=Pé, 6=Szo, 7=Vas
      (többet is lehet, vesszővel elválasztva, pl: 1,3,5)
  → Megjegyzés (opcionális, Enter = kihagyás)

[3.2 Szokás szerkesztése]
  → Szokás kiválasztása sorszámmal
  → Melyik mezőt módosítod: 1=Név, 2=Típus, 3=Megjegyzés, (ha heti: 4=Napok)
  → Új érték megadása

[3.3 Szokás törlése]
  → Szokás kiválasztása sorszámmal
  → Megerősítés (i/n) – törléskor a check-in history is törlődik

[0. Kilépés]
  → Automatikus mentés
  → "Viszlát, [név]!"
```

---

## 5. Perzisztencia részletek

### Szerializálás
- Minden adatosztály (`Habit`, `DailyHabit`, `WeeklyHabit`, `UserProfile`) implementálja a `Serializable` interfészt
- `serialVersionUID` legyen explicit megadva minden osztályban
- `DataManager.saveHabits()`: az egész `ArrayList<Habit>` objektumot egyetlen `ObjectOutputStream.writeObject()` hívással menti
- `DataManager.loadHabits()`: `ObjectInputStream.readObject()` + cast `ArrayList<Habit>`-ra
- Mentés időpontjai: explicit "Mentés" menüpont + automatikus mentés kilépéskor
- Ha a fájl nem létezik (első indítás), üres listát / null profilt ad vissza – nem dob hibát
- A `data/` mappát a program automatikusan létrehozza ha nem létezik

### Fájlok
```
projekt_gyökér/
├── data/
│   ├── habits.dat    (szerializált ArrayList<Habit>)
│   └── profile.dat   (szerializált UserProfile)
```

---

## 6. Streak és statisztika logika

### Streak számítás (`getCurrentStreak`)
- **Pozitív szokás:** A mai naptól visszafelé haladva számoljuk az egymást követő ütemezett napokat, amelyeken a szokás teljesítve volt. Az első nem-teljesített ütemezett napnál megáll.
- **Negatív szokás:** A mai naptól visszafelé haladva számoljuk az egymást követő ütemezett napokat, amelyeken a szokás NEM volt teljesítve (= sikeresen elkerülte). Az első teljesített napnál megáll.
- Nem ütemezett napok (pl. heti szokásnál a nem kijelölt napok) nem szakítják meg a streaket, egyszerűen átugorjuk őket.
- Ha a mai nap ütemezett de még nincs bejelölve, a streak 0-ról indul (pozitívnál) vagy folytatódik (negatívnál).

### Teljesítési arány (`getCompletionRate`)
- `teljesített_napok / ütemezett_napok` az adott időszakban
- Ha nincs ütemezett nap az időszakban, 0.0-t ad vissza (ne dobjon hibát)
- Jövőbeli napok nem számítanak bele

---

## 7. Gyűjtemény keretrendszer használat

| Gyűjtemény | Hol | Miért |
|---|---|---|
| `ArrayList<Habit>` | `HabitManager.habits` | Szokások rendezett listája, index alapú elérés a menühöz |
| `HashMap<LocalDate, Boolean>` | `Habit.checkInHistory` | Gyors lookup dátum alapján, hogy teljesítve volt-e |
| `EnumSet<DayOfWeek>` | `WeeklyHabit.scheduledDays` | Hatékony enum halmaz a heti napokhoz |

---

## 8. JUnit tesztelési terv

### `HabitTest` (min. 4 teszt)
1. `testDailyHabitIsScheduledForAnyDay()` – DailyHabit minden napra ütemezett
2. `testWeeklyHabitIsScheduledForCorrectDays()` – WeeklyHabit csak a megadott napokon ütemezett
3. `testCheckInAndIsCheckedIn()` – check-in bejelölése és lekérdezése
4. `testUncheckIn()` – check-in visszavonása

### `StatisticsServiceTest` (min. 4 teszt)
5. `testCurrentStreakPositiveHabit()` – pozitív szokás streak helyes számítása
6. `testCurrentStreakNegativeHabit()` – negatív szokás streak (egymást követő nem-teljesített napok)
7. `testCompletionRateFullyCompleted()` – 100%-os teljesítés
8. `testCompletionRatePartial()` – részleges teljesítés aránya
9. `testCompletionRateNoScheduledDays()` – ha nincs ütemezett nap, 0.0-t ad

### `HabitManagerTest` (min. 3 teszt)
10. `testAddAndGetHabit()` – szokás hozzáadása és lekérdezése
11. `testRemoveHabit()` – szokás törlése
12. `testGetTodayHabits()` – csak a mai napra ütemezett szokások szűrése

---

## 9. Projekt struktúra

```
HabitTracker/
├── src/
│   ├── model/
│   │   ├── Habit.java
│   │   ├── DailyHabit.java
│   │   ├── WeeklyHabit.java
│   │   ├── HabitType.java
│   │   └── UserProfile.java
│   ├── service/
│   │   ├── HabitManager.java
│   │   ├── StatisticsService.java
│   │   └── DataManager.java
│   ├── view/
│   │   ├── ConsoleUI.java
│   │   └── CalendarView.java
│   └── Main.java
├── test/
│   ├── model/
│   │   └── HabitTest.java
│   ├── service/
│   │   ├── StatisticsServiceTest.java
│   │   └── HabitManagerTest.java
├── data/
│   ├── habits.dat
│   └── profile.dat
├── SPEC.md
└── README.md
```

---

## 10. Implementációs megjegyzések Claude Code számára

- **Java verzió:** Használj Java 17+ feature-öket (pl. text block ha kell, de semmi preview feature)
- **Kódolás:** UTF-8 mindenhol, magyar ékezetes karakterek a konzolon (✓, 🔥 stb.)
- **Hibakezelés:** IOException-t kezelje a DataManager (try-catch, hibaüzenet a konzolra, ne crasheljen). ClassNotFoundException-t is (ha a .dat fájl régi verzió, inkább üres listával induljon).
- **Scanner:** Egyetlen Scanner példány az egész alkalmazásban (ConsoleUI-ban), ne zárd le amíg fut az app.
- **Szerializálás:** `serialVersionUID = 1L` minden Serializable osztályban.
- **Dátumkezelés:** `java.time.LocalDate`, `java.time.DayOfWeek` – NE használj `java.util.Date`-et.
- **Tesztelés:** JUnit 4 (`org.junit.Test`, `org.junit.Assert`, `@Test` annotáció, `assertEquals`, `assertTrue` stb.).
- **Ékezetek a menükben:** Magyar szövegek, de kódban angol osztály- és metódusnevek.
- **Mentés:** A `saveData()` hívódjon explicit mentéskor ÉS kilépéskor is.
