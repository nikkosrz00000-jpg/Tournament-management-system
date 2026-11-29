# Git Workflow: Branches, Commits, Merging and Release

Wherever you see `YOUR-USERNAME`, put in your own GitHub username. Run every command from the project folder.

## 0. One-time setup

```bash
git config --global user.name  "Galmandakh Tserenbat"
git config --global user.email "you@example.com"
```

## 1. Create the empty repository on GitHub (web)

1. GitHub -> **New repository** -> name: `tournament-management-system`.
2. Pick Public. If the course wants a private repo, pick Private and add your instructor as a collaborator.
3. Don't tick "Add README", ".gitignore" or "license", because the project already has them.
4. Copy the repository URL.

## 2. Initialise Git and make the first commit on `main`

All the project files are already in the folder. The ones you haven't added yet just stay *untracked* and follow you from branch to branch. That's handy, because it means you can split the work into small commits that each make sense on their own.

```bash
git init -b main
git add pom.xml .gitignore LICENSE
git commit -m "chore: set up Maven project, .gitignore and MIT license"

git remote add origin https://github.com/YOUR-USERNAME/tournament-management-system.git
git push -u origin main
```

## 3. Feature branches (one per feature, merged in this order)

Every branch starts from an up-to-date `main`. Merge them in this order, since the later code needs the earlier code.

```bash
# --- Exceptions ---
git switch -c feature/exceptions
git add src/main/java/com/tournament/exception
git commit -m "feat: add TournamentException and InvalidMatchResultException"
git push -u origin feature/exceptions
git switch main
git merge --no-ff feature/exceptions -m "Merge feature/exceptions (closes #2)"

# --- Model ---
git switch -c feature/model
git add src/main/java/com/tournament/model/InputRules.java \
        src/main/java/com/tournament/model/Player.java \
        src/main/java/com/tournament/model/StarterPlayer.java \
        src/main/java/com/tournament/model/SubstitutePlayer.java
git commit -m "feat: add abstract Player with Starter and Substitute subclasses"
git add src/main/java/com/tournament/model/Team.java
git commit -m "feat: add Team with player list and natural ordering by name"
git add src/main/java/com/tournament/model/Match.java src/main/java/com/tournament/model/Tournament.java
git commit -m "feat: add Match (result validation, byes) and Tournament models"
git push -u origin feature/model
git switch main
git merge --no-ff feature/model -m "Merge feature/model (closes #3, #4, #5)"

# --- Strategy pattern ---
git switch -c feature/seeding-strategy
git add src/main/java/com/tournament/strategy
git commit -m "feat: add SeedingStrategy with random and alphabetical implementations"
git push -u origin feature/seeding-strategy
git switch main
git merge --no-ff feature/seeding-strategy -m "Merge feature/seeding-strategy (closes #6)"

# --- Services ---
git switch -c feature/services
git add src/main/java/com/tournament/service/TeamService.java
git commit -m "feat: add TeamService with duplicate check and Comparator sorting"
git add src/main/java/com/tournament/service/TournamentService.java
git commit -m "feat: add TournamentService (bracket generation, byes, winner advancement)"
git push -u origin feature/services
git switch main
git merge --no-ff feature/services -m "Merge feature/services (closes #7, #8)"

# --- Persistence ---
git switch -c feature/persistence
git add src/main/java/com/tournament/persistence
git commit -m "feat: add FileDataStore to save and load data (try-with-resources)"
git push -u origin feature/persistence
git switch main
git merge --no-ff feature/persistence -m "Merge feature/persistence (closes #9)"

# --- Console UI ---
git switch -c feature/console-ui
git add src/main/java/com/tournament/ui src/main/java/com/tournament/Main.java
git commit -m "feat: add console menu, bracket printer and Main entry point"
git push -u origin feature/console-ui
git switch main
git merge --no-ff feature/console-ui -m "Merge feature/console-ui (closes #10)"

# --- Documentation ---
git switch -c docs/documentation
git add README.md docs
git commit -m "docs: add README, UML class diagram, user stories and project docs"
git push -u origin docs/documentation
git switch main
git merge --no-ff docs/documentation -m "Merge docs/documentation (closes #11)"

git push origin main
```

> If you'd rather, open a **Pull Request** on GitHub for each pushed branch and click *Merge pull request* there instead
> of running `git merge` locally. Then run `git switch main && git pull` before you start the next branch.

To make sure nothing got left behind, run `git status`. It should say *nothing to commit, working tree clean*.

## 4. Verify like your instructor will

```bash
cd ..
git clone https://github.com/YOUR-USERNAME/tournament-management-system.git test-clone
cd test-clone
mvn clean package
java -jar target/tournament-management-system-1.0.0.jar
```

## 5. Final release v1.0.0

```bash
git switch main
git pull
git tag -a v1.0.0 -m "Release v1.0.0: Tournament Management System"
git push origin v1.0.0
```

Then on GitHub, go to **Releases -> Draft a new release**, choose the tag `v1.0.0` and use `v1.0.0` as the title. Add short release notes (the features list works fine), optionally attach `target/tournament-management-system-1.0.0.jar`, and click **Publish release**.

If you have the GitHub CLI installed, this does the same thing in one line: `gh release create v1.0.0 target/tournament-management-system-1.0.0.jar --title "v1.0.0" --notes "First stable release"`.

## 6. Commit message style

Start each message with a short prefix, then write a clear sentence in the imperative mood:
`feat:` new feature, `fix:` bug fix, `docs:` documentation, `chore:` setup/config, `refactor:` cleanup, `test:` tests.
