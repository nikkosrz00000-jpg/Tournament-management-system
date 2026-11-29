# Tournament Management System

This is a small Java app that runs an esports tournament from the console. It uses the **Single Elimination** format: lose once and you're out. I made it for my *Programming 2* course to get comfortable with object-oriented programming in Java.

- **Author:** Galmandakh Tserenbat
- **Course:** Programming 2, University of Pécs
- **Version:** 1.0.0

## What it does

- Register and remove teams (name, country, players)
- Show all the teams, sorted by name or by country
- Let you pick a **seeding strategy** (Random or Alphabetical) and build the bracket for you
- Give out byes when the number of teams isn't a power of two
- Take match results: you pick the winner and type in the scores, and it checks them
- Push winners into the next round on its own
- Print the bracket round by round, and show the champion at the end
- Save everything to a file and load it again next time you start it

## What you need

| Tool | Version |
|------|---------|
| Java JDK | 17 or newer |
| Apache Maven | 3.6 or newer |

Not sure what you have? Run `java -version` and `mvn -version`.

## Build and run

```bash
git clone https://github.com/YOUR-USERNAME/tournament-management-system.git
cd tournament-management-system

mvn clean package
java -jar target/tournament-management-system-1.0.0.jar
```

Don't want to build the jar? This works too:

```bash
mvn compile
java -cp target/classes com.tournament.Main
```

The app keeps its data in `tournament-data.txt`, in whatever folder you start it from. Git ignores that file. If you want to start over with nothing, just delete it.

## Example session

```
=== Tournament Management System (Single Elimination) ===
No save file found. Starting with empty data.

----------- MENU -----------
1. Register a team
...
Choose an option: 1
Team name: G2
Country: Hungary
Add players (leave the player name empty to finish).
  Player name: Ilya Osipov
  Nickname: m0NESY
  Role - (S)tarter or (B)ench substitute [S]: S
  Player name:
Team registered: G2 (Hungary)
```

Say you register 5 teams (NAVI, SPIRIT, MOUZ, G2, VITALITY). Choose **4. Create tournament**, then **2. Alphabetical**, and you get this:

```
=== Cup (Seeding: Alphabetical) ===

--- Quarter-final ---
  Match 1: G2 - BYE (advances automatically)
  Match 2: MOUZ - BYE (advances automatically)
  Match 3: NAVI - BYE (advances automatically)
  Match 4: SPIRIT vs VITALITY

--- Semi-final ---
  Match 1: G2 vs MOUZ
  Match 2: NAVI vs TBD

--- Final ---
  Match 1: TBD vs TBD

Champion: not decided yet
```

Now choose **6. Enter match result**, pick a match, choose the winner and type in the scores. Keep going until the final is done, and you'll see this:

```
CHAMPION: G2
```

### Good to know

- You need at least 2 teams to start a tournament.
- Team names have to be unique. Capital letters don't count, so `navi` and `NAVI` are the same team. You also can't use the `|` character anywhere, because the save file uses it to split fields.
- Once a tournament exists, you can't add or remove teams. Want to change something? Use **9. Reset tournament**. Your teams stay.
- The winner needs a **higher** score than the loser. There are no draws in elimination.
- Round 1 pairs the 1st seed with the last, the 2nd with the second-to-last, and so on. Any empty spots become byes.
- **0** saves and exits. Option 8 saves whenever you want.

## Project structure

```
tournament-management-system/
├── pom.xml                        Maven build file
├── README.md
├── LICENSE                        MIT
├── .gitignore
├── docs/
│   ├── uml-class-diagram.md
│   ├── user-stories.md
│   ├── github-issues-backlog.md
│   └── git-workflow.md
└── src/main/java/com/tournament/
    ├── Main.java                  entry point
    ├── model/
    │   ├── Player.java            abstract base class
    │   ├── StarterPlayer.java
    │   ├── SubstitutePlayer.java
    │   ├── Team.java
    │   ├── Match.java
    │   ├── Tournament.java
    │   └── InputRules.java        input validation
    ├── strategy/
    │   ├── SeedingStrategy.java   the interface
    │   ├── RandomSeedingStrategy.java
    │   └── AlphabeticalSeedingStrategy.java
    ├── service/
    │   ├── TeamService.java
    │   └── TournamentService.java
    ├── exception/
    │   ├── TournamentException.java
    │   └── InvalidMatchResultException.java
    ├── persistence/
    │   └── FileDataStore.java     save and load
    └── ui/
        ├── ConsoleMenu.java       the menu
        └── BracketPrinter.java    prints the bracket
```

## Design pattern: Strategy

**The problem:** before the bracket gets built, the teams need an order, and there's more than one way to get one. I could have thrown `if (random) ... else if (alphabetical) ...` into `TournamentService`. It would work, but it gets messy quickly and every new option means digging back into that class.

**The fix:** one common interface, and one small class for each way of ordering teams.

```java
public interface SeedingStrategy {
    List<Team> seed(List<Team> teams);
    String getName();
}
```

| Role | Class |
|------|-------|
| Strategy (interface) | `SeedingStrategy` |
| Concrete strategies | `RandomSeedingStrategy` (shuffles), `AlphabeticalSeedingStrategy` (sorts by name) |
| Context | `TournamentService.createTournament(name, strategy)` |
| Client | `ConsoleMenu` (creates the strategy the user selected) |

`TournamentService` just calls `strategy.seed(teams)`. It never finds out which strategy it got. So if I want another seeding method later, say "by country", I write one new class that implements `SeedingStrategy` and I'm done. Nothing else changes, and that's the Open/Closed Principle.

## Where the OOP concepts are

**Encapsulation:** every field in the `model` classes is `private`. You get to them through constructors, getters and setters, and those check the input using `InputRules`. `Team.getPlayers()` gives back a copy, so nothing outside the class can mess with the real list. `Match` checks its own result in `recordResult`.

**Abstraction:** `Player` is an abstract class with two abstract methods, `getRole()` and `describe()`. `SeedingStrategy` is an interface, so the rest of the code never sees how the seeding really works.

**Inheritance:** `StarterPlayer` and `SubstitutePlayer` extend `Player` and reuse its name and nickname fields. `InvalidMatchResultException` extends `TournamentException`.

**Polymorphism:** a `Team` holds `Player` objects. When I call `player.describe()`, Java runs the `StarterPlayer` or `SubstitutePlayer` version depending on what the object really is. `SeedingStrategy.seed(...)` does the same thing.

**Relationships:** a Team *has* Players (aggregation). A Tournament *contains* Matches (composition). A Match *refers to* Teams. The services *use* the models. There's more in `docs/uml-class-diagram.md`.

**Collections and generics:** I used `ArrayList<Team>`, `ArrayList<Match>` and `List<Player>`. For sorting there's `Comparable` (`Team.compareTo`, by name) and `Comparator` (`TeamService.getTeamsSortedByCountry`).

**Exceptions:** `TournamentException` is for invalid operations, like adding a duplicate team or removing a team in the middle of a tournament. `InvalidMatchResultException` is for a bad winner, bad scores, or a match that's already been played. Both are checked exceptions, and `ConsoleMenu` catches them.

**Persistence:** `FileDataStore` saves and loads a plain text file you can read yourself, using `java.nio.file.Files`.

**try-with-resources:** I use it for the `BufferedWriter` and `BufferedReader` in `FileDataStore`, and for the `Scanner` in `Main`.

**Design pattern:** Strategy (see above).

## Save file format

```
TEAM|G2|Hungary
PLAYER|STARTER|Ilya Osipov|m0NESY
TOURNAMENT|Cup|Alphabetical|3
MATCH|1|3|SPIRIT|VITALITY|SPIRIT|3|1|true
```

A `MATCH` line holds, in order: round | index | teamA | teamB | winner | scoreA | scoreB | completed.

## More docs

- [UML class diagram](docs/uml-class-diagram.md)
- [User stories](docs/user-stories.md)
- [GitHub issues backlog](docs/github-issues-backlog.md)
- [Git workflow and release instructions](docs/git-workflow.md)

## What I'd add next

JUnit tests, double elimination, and maybe a GUI.

## License

MIT. See [LICENSE](LICENSE).
