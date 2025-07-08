package PokerTournament;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/*
*
* HeuristicBot determines the best action by given cards, the higher card rank, the more aggressive action will be played
* The bet/raise amount is also determined by the card rank in the hand
* 1. low number cards : check, fold
* 2. less than a pair: call, check, fold
* 3. less than two pairs: bet, call, check
* 4. greater than two pairs : bet, raise, call, check
*
 */
public class HeuristicBot extends pokerPlayer {
    double cardRank = 0.0;
    int numRaises = 0;
    // Can be one of ANTE(default), HOLE(0), FLOP(3), RIVER(4), TURN(5)
    pokerGame.Phases currentPhase = pokerGame.Phases.ANTE;
    pokerGame.Phases prevPhase = pokerGame.Phases.ANTE;

    public HeuristicBot(String name, int chips ) {
        super(name, chips);
    }

    public String[][] getBestHandOutOfSix() {
        // Copied from pokerPlayer.showHand with some modification for the 6 cards
        String[][] cardsAvailable = new String[6][2];
        String[][] bestHand = new String[5][2];
        String[][] testHand = new String[5][2];
        double bestHandRank = 0.0;

        cardsAvailable[0] = (String[])(holeCards.toArray())[0];
        cardsAvailable[1] = (String[])(holeCards.toArray())[1];

        String[][] tc = tableCards.toArray(new String[0][0]);
        int a = 2;
        for ( String[] c : tc ) {
            cardsAvailable[a++] = c;
        }
        if ( a != 6 ) {
            // The player has not submitted enough cards
            bestHand = cardsAvailable;
            PokerTournament.debugWrite( "Cannot determine best hand on fewer than 6 cards.");
        } else {
            for( int i = 0; i<cardsAvailable.length; i++ ) {
                testHand[0] = cardsAvailable[i];
                for ( int j = i+1; j < cardsAvailable.length; j++ ) {
                    testHand[1] = cardsAvailable[j];
                    for ( int k = j+1; k < cardsAvailable.length; k++ ) {
                        testHand[2] = cardsAvailable[k];
                        for ( int l = k+1; l < cardsAvailable.length; l++ ) {
                            testHand[3] = cardsAvailable[l];
                            for ( int m = l+1; m < cardsAvailable.length; m++ ) {
                                testHand[4] = cardsAvailable[m];
                                double testRank = pokerDealer.rankHand( testHand, name,false );
                                if ( testRank > bestHandRank ) {
                                    bestHandRank = testRank;
                                    bestHand = Arrays.copyOf( testHand, testHand.length );
                                }
                            }//m
                        }//l
                    }//k
                }//j
            }//i
        }
        return bestHand;
    }

    String[][] getBestCards(List<String[]> holeCards, List<String[]> tableCards) {
        if (tableCards.size() == 3) {
            String[][] combined = new String[5][2];
            List<String[]> combinedArray = new ArrayList<>();
            combinedArray.addAll(holeCards);
            combinedArray.addAll(tableCards);
            combinedArray.toArray(combined);
            return combined;
        }
        else if (tableCards.size() == 4) {
            return getBestHandOutOfSix();
        }
        else if (tableCards.size() == 5) {
            return showHand();
        }
        else {
            throw new RuntimeException("Can't get the best cards");
        }
    }

    void printCards() {
        if (PokerTournament.quiet) {
            return;
        }
        System.out.print("Hole: ");
        for(var cards : holeCards){
            System.out.print(String.join("", cards) + " ");
        }
        System.out.println();
        System.out.print("Table: ");
        for(var cards : tableCards){
            System.out.print(String.join("", cards) + " ");
        }
        System.out.println();
    }

    double rankCards(List<String[]> holeCards, List<String[]> tableCards) {
        if (tableCards.size() >= 3) {
            return pokerDealer.rankHand(getBestCards(holeCards, tableCards), "Master Heuristic", true);
        }
        if (holeCards.size() != 2) {
            return 0;
        }

        // HOLE phase
        double cardRank = 0;
        int[] ranks = new int[ holeCards.size() ];
        for(int i = 0; i < holeCards.size(); ++i) {
            switch ( holeCards.get(i)[ Deck.RANK ] ) {
                case "A": ranks[i] = 14; break;
                case "K": ranks[i] = 13; break;
                case "Q": ranks[i] = 12; break;
                case "J": ranks[i] = 11; break;
                case "T": ranks[i] = 10; break;
                default:
                    ranks[i] = Integer.parseInt( holeCards.get(i)[ Deck.RANK ] );
            }
        }
        // sum of two cards number multiplayer by the constant to make the similar to 5 cards rank
        cardRank = (ranks[0] + ranks[1]) * 0.07;
        if (ranks[0] == ranks[1]) {
            // double the rank if it's already a pair
            cardRank *= 2.0;
        }
        return cardRank;
    }

    pokerGame.Phases getCurrentPhase() {
        if (tableCards.size() == 0) {
            return pokerGame.Phases.HOLE;
        }
        else if (tableCards.size() <= 3) {
            return pokerGame.Phases.FLOP;
        }
        else if (tableCards.size() <= 3) {
            return pokerGame.Phases.RIVER;
        }
        else {
            return pokerGame.Phases.TURN;
        }
    }

    public String getNextActionByRank(List<String> actions, double cardRank, int numRaised) {
        if (cardRank < 0.5) {
            // low rate cards : check or fold
            if (actions.contains("check"))
                return ("check");
            else if (actions.contains("fold"))
                return ("fold");
        } else if (cardRank < 1.0) {
            // less than a pair : call(no more times than the card rank), check, fold
            if (actions.contains("call") && numRaised < cardRank)
                return ("call");
            else if (actions.contains("check"))
                return ("check");
            else if (actions.contains("fold"))
                return ("fold");
        } else if (cardRank < 2.0) {
            // less than two pairs : bet, call, check
            if (actions.contains("bet")) {
                return ("bet");
            } else if (actions.contains("call")) {
                return ("call");
            } else if (actions.contains("check")) {
                return ("check");
            }
        } else {
            // greater than two pairs : bet, raise(no more times than the card rank), call, check
            if (actions.contains("bet")) {
                return ("bet");
            } else if (actions.contains("raise") && numRaised < cardRank) {
                return ("raise");
            } else if (actions.contains("call")) {
                return ("call");
            } else if (actions.contains("check")) {
                return ("check");
            }
        }

        return "";
    }

    @Override
    public String chooseAction(List<String> actions) {
        printCards();
        currentPhase = getCurrentPhase();
        cardRank = rankCards(holeCards, tableCards);
        String nextAction = getNextActionByRank(actions, cardRank, numRaises);
        if (nextAction != "") {
            return runAction(nextAction);
        }

        // in the absence of a preferred option default to a random move
        return runAction(actions.get( new SecureRandom().nextInt( actions.size() ) ) );
    }

    String runAction(String action) {
        if(action == "raise") {
            numRaises += 1;
        }
        else {
            if (prevPhase == currentPhase) {
                numRaises += 1;
            }
            else {
                numRaises = 0;
            }
            if (action == "fold" || action == "show" || action == "muck") {
                currentPhase = pokerGame.Phases.ANTE;
                numRaises = 0;
            }
        }
        prevPhase = currentPhase;
        PokerTournament.debugWrite("HeuristicBot.chooseAction, card rank = " + cardRank + " : " + action);

        return action;
    }

    @Override
    public int betAmount() {
        int amount = betOrRaiseAmount();
        PokerTournament.debugWrite("HeuristicBot.betAmount, card rank = " + cardRank + ", bet = " + amount);
        return amount;
    }

    @Override
    public int raiseAmount() {
        int amount = betOrRaiseAmount();
        PokerTournament.debugWrite("HeuristicBot.raiseAmount, card rank = " + cardRank + ", raise = " + amount);
        return amount;
    }

    int betOrRaiseAmount() {
        if (cardRank < 0.5) {
            return 0;
        }
        else if (cardRank < 1.0) {
            // min bet if it's less than a pair
            return Math.min( chipTotal, rules[MINBET] );
        }
        else {
            // max bet if it's better than 3 of kind(3.x) to straight(4.x)
            return Math.min( chipTotal, (int)(rules[MAXBET] * cardRank / 3.6) );
        }
    }

    @Override
    public void userNotification(String msg) {
        PokerTournament.debugWrite("HeuristicBot notification: " + msg);
    }
}
