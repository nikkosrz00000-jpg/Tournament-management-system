# User Stories

All of these are from the point of view of a **tournament organizer** using the console app.

| ID | User story | Acceptance criteria |
|----|-----------|---------------------|
| US-01 | As an organizer, I want to register a team with a name, country and players, so that it can take part in the tournament. | The team appears in the team list; empty names and duplicate names are rejected. |
| US-02 | As an organizer, I want to remove a team, so that I can fix mistakes. | The team disappears from the list; an unknown name shows an error. |
| US-03 | As an organizer, I want to display all teams sorted by name or by country, so that I can check the registrations. | The list shows each team with its players in the chosen order. |
| US-04 | As an organizer, I want to choose how teams are seeded (random or alphabetical), so that I control the bracket order. | Both options are offered; alphabetical seeding always gives the same order. |
| US-05 | As an organizer, I want the bracket and first-round matches generated automatically, so that I do not have to build it by hand. | At least 2 teams are required; if the number of teams isn't a power of two, some teams get a bye. |
| US-06 | As an organizer, I want to enter a match result and choose the winner, so that the tournament can continue. | Scores are validated (winner must have the higher score); a played match cannot be played again. |
| US-07 | As an organizer, I want winners to move to the next round automatically, so that the bracket stays correct. | After a result, the winner appears in the correct next-round match. |
| US-08 | As an organizer, I want to display the bracket and the champion, so that I can see the tournament status. | Rounds are shown as Quarter-final / Semi-final / Final; the champion is shown after the final. |
| US-09 | As an organizer, I want my data saved to a file and loaded when I start the program, so that I do not lose my work. | Closing and reopening the program restores teams, players, bracket and results. |
| US-10 | As an organizer, I want to reset the tournament, so that I can start a new one with the same teams. | The bracket is deleted, the teams stay, and they can be edited again. |
