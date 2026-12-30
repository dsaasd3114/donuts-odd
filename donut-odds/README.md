# Donut Odds Toolkit (Fabric 1.21.11)

A client-side utility for recording your own bets and checking published provably-fair data. It does not modify server packets, RNG, casino outcomes, or other players' data.

## Features
- **Bet tracker:** records wager and returned amount for the current game session; displays wins, losses, total wagered, returned, and net.
- **Expected-value analyzer:** enter a win probability and total-return multiplier to calculate expected net per unit wager and break-even probability. It is arithmetic, not a predictor.
- **Commitment verifier:** computes SHA-256 over the 64-character server-seed hex string encoded as UTF-8, matching the previously specified DonutCLASH commitment format.
- **HMAC sample verifier:** decodes the server seed hex as the HMAC-SHA256 key and checks the message `clientSeed:nonce:k`; enter the `k` counter for the bet (do not restart it between rolls). Shows digest and first four bytes as a big-endian unsigned integer.
- **Pattern analysis:** use the analyzer with observed historical probability inputs; past outcomes do not predict future independent rolls.
- **In-game GUI:** press **O** to open.

## Build
Requires JDK 21 and Gradle 9.2.1. Run `gradle build`; the remapped mod jar will be in `build/libs/`.

## Install
Install Fabric Loader for Minecraft Java 1.21.11, put the built jar and Fabric API for 1.21.11 into `%appdata%\\.minecraft\\mods`, then launch the Fabric profile.

## Important limitations
- Tracker entries are session-only and reset when the game closes; the Reset session button clears them immediately.
- The verifier checks the stated algorithm and provided inputs only. A match does not prove the casino used that algorithm correctly or that a particular bet was fair unless all required inputs and counter rules are independently confirmed.
- The client cannot see private server seeds or force a win. It cannot guarantee profitable bets.
