# Poker Tournament Bot

A Java-based Texas Hold'em tournament simulator for experimenting with poker decision strategies. The project runs a custom heuristic bot against simple baseline opponents and reports tournament results, including wins and average bust round.

## Features

- Simulates Texas Hold'em tournament play with configurable starting chips, big blind, and blind progression.
- Includes a custom `HeuristicBot` and baseline random, fold, call, and maximum-bet opponents.
- Evaluates hole cards and community-card hands to guide the heuristic bot's action selection and bet sizing.
- Prints tournament results, including each bot's win count and average bust round.
- Supports an optional human player through the existing `humanPlayer` class.

The heuristic is a rule-based strategy for experimentation; it is not a solver or a guarantee of optimal play.

## Requirements

- Java 10 or later (`var` is used in the source code).
- No third-party Java libraries are required.

## Build and run

From the repository root:

```bash
mkdir -p out
javac -d out pokerBot/*.java
java -cp out PokerTournament.PokerTournament
```

The program runs the tournament configuration set in `PokerTournament.java`. The current defaults are a big blind of `100`, a starting stack of `10185`, blind progression every `15` turns, and one tournament run.

## Bots

The default lineup is registered in `PokerTournament.loadPlayers`:

| Bot | Style |
| --- | --- |
| `HeuristicBot` | Uses hand-strength scoring and rule-based action and bet sizing. |
| `randBot` | Chooses randomly among available actions. |
| `foldBot` | Baseline that tends to fold. |
| `callBot` | Baseline that tends to call. |
| `maxBetBot` | Baseline that tends to bet or raise aggressively. |

To add or remove a bot from the tournament, update the `players` list in `PokerTournament.loadPlayers`. The `humanPlayer` implementation is present but is not part of the default lineup.

## How the heuristic bot works

`HeuristicBot` evaluates its hole cards before the flop and evaluates its hand against the community cards as the board is dealt. It uses the resulting hand rank and the available actions to choose whether to check, fold, call, bet, or raise. Its bet and raise amounts scale with the hand rank and are bounded by its chip stack and the game's configured limits.

This is an intentionally straightforward heuristic that can be modified to experiment with alternative hand scoring, action thresholds, and bet sizing.

## Project structure

```text
.
├── pokerBot/
│   ├── PokerTournament.java   # Entry point, tournament configuration, and bot lineup
│   ├── HeuristicBot.java      # Custom rule-based bot
│   ├── pokerGame.java         # Tournament game flow and betting rounds
│   ├── pokerDealer.java       # Dealing and hand-ranking utilities
│   ├── pokerPlayer.java       # Base player behavior
│   ├── Deck.java              # Deck and card utilities
│   └── ...                    # Baseline bots and optional human player
├── Problem-poker.pdf
└── Strategy Explanation_000826385.pdf
```

## Known limitations

The repository's `to-do_and_known-issues.txt` notes that side pots are temporarily disabled. As a result, all-in pots may not be divided correctly. It also notes that betting actions should be restricted when only one player can still act and the other players have folded or gone all-in. Keep these limitations in mind when interpreting tournament results.
