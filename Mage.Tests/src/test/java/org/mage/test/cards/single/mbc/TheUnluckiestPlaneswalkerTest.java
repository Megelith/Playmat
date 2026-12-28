package org.mage.test.cards.single.mbc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author playmat
 */
public class TheUnluckiestPlaneswalkerTest extends CardTestPlayerBase {

    @Test
    public void test_Plus1CreatesGremlinOnAuraCast_AndMinus3DrawsAndMovesCurse() {
        addCard(Zone.BATTLEFIELD, playerA, "The Unluckiest Planeswalker");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 1);
        addCard(Zone.HAND, playerA, "Curse of the Pierced Heart"); // {1}{R} Enchant player
        addCard(Zone.HAND, playerA, "Shock");

        // Turn 1: +1 for {R}, spend it + Mountain to cast Curse of the Pierced Heart enchanting playerA -> creates 1/1 Gremlin
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "+1: Add one mana");
        setChoice(playerA, "Red");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Curse of the Pierced Heart", playerA);

        setChoice(playerA, false); // Curse of the Pierced Heart upkeep: do not redirect to planeswalker
        // Turn 3: -3 discards Shock, draws 2 (1 Aura controlled * 2), and moves Curse of the Pierced Heart from playerA to playerB
        activateAbility(3, PhaseStep.PRECOMBAT_MAIN, playerA, "-3: Discard your hand");

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, "Gremlin Token", 1);
        assertGraveyardCount(playerA, "Shock", 1);
        // Turn 3 draw (1) + -3 draw (2) = 3 cards in hand
        assertHandCount(playerA, 2);
        // Curse of the Pierced Heart is now attached to playerB
        Assert.assertTrue("Curse should be attached to playerB",
                playerB.getAttachments().stream().anyMatch(id -> currentGame.getPermanent(id).getName().equals("Curse of the Pierced Heart")));
        Assert.assertFalse("Curse should no longer be attached to playerA",
                playerA.getAttachments().stream().anyMatch(id -> currentGame.getPermanent(id).getName().equals("Curse of the Pierced Heart")));
    }
}
