package org.mage.test.cards.single.trk;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author playmat
 */
public class QuarkHumbleProprietorTest extends CardTestPlayerBase {

    @Test
    public void test_CreatesTreasureEachUpkeep_AndCantSacrificeTreasure() {
        addCard(Zone.BATTLEFIELD, playerA, "Quark, Humble Proprietor");
        addCard(Zone.HAND, playerA, "Deadly Dispute"); // {1}{B}, additional cost: sacrifice an artifact or creature
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 2);

        // Turn 1 upkeep (playerA) -> 1 Treasure
        // Turn 2 upkeep (playerB) -> 2 Treasures
        // Turn 3 main (playerA) -> 3 Treasures, cannot sacrifice Treasure for mana
        checkPlayableAbility("cant sac treasure for mana", 3, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}, Sacrifice", false);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, "Treasure Token", 3);
    }

    @Test
    public void test_CantSacrificeTreasureToForcedSacrifice() {
        addCard(Zone.BATTLEFIELD, playerA, "Quark, Humble Proprietor");
        addCard(Zone.HAND, playerA, "Crack the Earth"); // {R}, Each player sacrifices a permanent
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 1);

        // Turn 1 upkeep -> 1 Treasure Token
        // Turn 1 main -> cast Crack the Earth; playerA can't sac Treasure, must sac Quark or Mountain
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Crack the Earth");
        setChoice(playerA, "Mountain");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, "Treasure Token", 1);
        assertPermanentCount(playerA, "Quark, Humble Proprietor", 1);
    }
}
