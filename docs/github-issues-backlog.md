# Suggested GitHub Issues Backlog

Create these in the **Issues** tab and use the labels from the last column. Add the issue number to your commit or merge message (like `Closes #3`) and GitHub links the commit and closes the issue for you. I'd put them all in a **v1.0.0** milestone.

| # | Title | Description / tasks | Labels |
|---|-------|---------------------|--------|
| 1 | Set up Maven project and repository files | `pom.xml`, `.gitignore`, `LICENSE`, base package layout | `setup` |
| 2 | Add custom exceptions | `TournamentException`, `InvalidMatchResultException` | `feature` |
| 3 | Implement Player hierarchy | Abstract `Player`, `StarterPlayer`, `SubstitutePlayer` with validation | `feature` |
| 4 | Implement Team model | Fields, getters/setters, player list, `Comparable<Team>` | `feature` |
| 5 | Implement Match and Tournament models | Match result validation, bye logic, round names, champion lookup | `feature` |
| 6 | Implement Strategy pattern for seeding | `SeedingStrategy`, `RandomSeedingStrategy`, `AlphabeticalSeedingStrategy` | `feature`, `design-pattern` |
| 7 | Implement TeamService | Register/remove teams, duplicate check, sorting with Comparable and Comparator | `feature` |
| 8 | Implement TournamentService | Bracket generation, byes, record results, advance winners | `feature` |
| 9 | Implement file persistence | `FileDataStore` save/load with try-with-resources | `feature` |
| 10 | Implement console menu and bracket display | `ConsoleMenu`, `BracketPrinter`, `Main` | `feature` |
| 11 | Write README and docs | README, UML diagram, user stories | `documentation` |
| 12 | Manual testing and bug fixing | Test 2, 3, 4, 5 and 8 teams; test invalid input; test save/load | `testing` |
| 13 | Prepare v1.0.0 release | Final check, tag, GitHub release | `release` |
| 14 | (Optional, future) Add JUnit tests | Unit tests for `Match.recordResult` and seeding strategies | `enhancement` |
