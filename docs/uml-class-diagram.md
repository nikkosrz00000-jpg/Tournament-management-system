# UML Class Diagram

I wrote the diagram in [Mermaid](https://mermaid.js.org/), and GitHub draws it for you automatically. Need a PNG or SVG for a report? Paste the code block into <https://mermaid.live> and export it from there.

```mermaid
classDiagram
    direction TB

    class Player {
        <<abstract>>
        -String name
        -String nickname
        +getName() String
        +setName(String)
        +getNickname() String
        +setNickname(String)
        +getRole()* String
        +describe()* String
    }
    class StarterPlayer {
        +getRole() String
        +describe() String
    }
    class SubstitutePlayer {
        +getRole() String
        +describe() String
    }
    class Team {
        -String name
        -String country
        -List~Player~ players
        +getName() String
        +getCountry() String
        +getPlayers() List~Player~
        +addPlayer(Player)
        +compareTo(Team) int
    }
    class Match {
        -int roundNumber
        -int matchIndex
        -Team teamA
        -Team teamB
        -Team winner
        -int scoreA
        -int scoreB
        -boolean completed
        +isReady() boolean
        +isBye() boolean
        +markAsBye()
        +recordResult(Team, int, int)
        +getSummary() String
    }
    class Tournament {
        -String name
        -String seedingStrategyName
        -int totalRounds
        -List~Match~ matches
        +getMatchesInRound(int) List~Match~
        +findMatch(int, int) Match
        +isFinished() boolean
        +getChampion() Team
        +getRoundName(int) String
    }
    class SeedingStrategy {
        <<interface>>
        +seed(List~Team~) List~Team~
        +getName() String
    }
    class RandomSeedingStrategy {
        +seed(List~Team~) List~Team~
        +getName() String
    }
    class AlphabeticalSeedingStrategy {
        +seed(List~Team~) List~Team~
        +getName() String
    }
    class TeamService {
        -List~Team~ teams
        -boolean locked
        +addTeam(Team)
        +removeTeam(String)
        +findTeam(String) Team
        +getTeamsSortedByName() List~Team~
        +getTeamsSortedByCountry() List~Team~
    }
    class TournamentService {
        -Tournament tournament
        +createTournament(String, SeedingStrategy) Tournament
        +getReadyMatches() List~Match~
        +recordResult(Match, Team, int, int)
        +getChampion() Team
        +reset()
    }
    class FileDataStore {
        -Path path
        +save(TeamService, TournamentService)
        +load(TeamService, TournamentService) boolean
    }
    class ConsoleMenu {
        +run()
    }
    class BracketPrinter {
        +print(Tournament)
    }
    class TournamentException {
        <<exception>>
    }
    class InvalidMatchResultException {
        <<exception>>
    }

    Player <|-- StarterPlayer
    Player <|-- SubstitutePlayer
    SeedingStrategy <|.. RandomSeedingStrategy
    SeedingStrategy <|.. AlphabeticalSeedingStrategy
    TournamentException <|-- InvalidMatchResultException

    Team "1" o-- "0..*" Player : has
    Tournament "1" *-- "1..*" Match : contains
    Match "0..*" --> "0..2" Team : plays / winner
    TeamService "1" o-- "0..*" Team : manages
    TournamentService --> TeamService : uses
    TournamentService --> Tournament : manages
    TournamentService ..> SeedingStrategy : uses (Strategy pattern)
    Match ..> InvalidMatchResultException : throws
    TeamService ..> TournamentException : throws
    FileDataStore ..> TeamService : saves / loads
    FileDataStore ..> TournamentService : saves / loads
    ConsoleMenu --> TeamService
    ConsoleMenu --> TournamentService
    ConsoleMenu --> FileDataStore
    ConsoleMenu --> BracketPrinter
```

## The relationships in plain words

- **Team has Players** (aggregation): a team keeps a list of its players.
- **Tournament contains Matches** (composition): a match doesn't mean anything outside the tournament it belongs to.
- **Match refers to Teams**: a match has two teams (which might not be known yet) and, once it's played, a winner.
- **TournamentService uses SeedingStrategy**: it doesn't know or care which concrete strategy it was given (that's the Strategy pattern).
