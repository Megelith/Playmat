package org.mage.test.cards.single.trk;

import mage.abilities.keyword.HasteAbility;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author playmat
 */
public class TheWrathOfKhanTest extends CardTestPlayerBase {

    @Test
    public void test_ChapterI_Deals4AndStealsAtBeginCombat_ChapterII_ExileDraw_ChapterIII_Sacrifice() {
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        addCard(Zone.HAND, playerA, "The Wrath of Khan");
        addCard(Zone.HAND, playerA, "Shock"); // card to exile for Chapter II

        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant", 1); // 3/3 (dies to 4 dmg? Use 5/5!)
        addCard(Zone.BATTLEFIELD, playerB, "Shivan Dragon", 1); // 5/5

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "The Wrath of Khan");
        addTarget(playerA, "Shivan Dragon"); // 4 damage, then steal at next combat

        // Before combat, Shivan Dragon is still controlled by playerB with 4 damage
        checkPermanentCount("before combat", 1, PhaseStep.PRECOMBAT_MAIN, playerB, "Shivan Dragon", 1);

        // At beginning of combat, playerA gains control of Shivan Dragon, untaps it, it gains haste
        checkPermanentCount("during combat", 1, PhaseStep.DECLARE_ATTACKERS, playerA, "Shivan Dragon", 1);
        checkAbility("has haste", 1, PhaseStep.DECLARE_ATTACKERS, playerA, "Shivan Dragon", HasteAbility.class, true);
        attack(1, playerA, "Shivan Dragon");

        // Turn 3 upkeep/draw -> Chapter II: exile Shock to draw 1
        setChoice(playerA, true);
        setChoice(playerA, "Shock");

        // Turn 5 draw -> Chapter III: playerB sacrifices a nontoken permanent (Hill Giant or Shivan Dragon)
        setChoice(playerB, "Hill Giant");

        setStrictChooseMode(true);
        setStopAt(5, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertExileCount(playerA, "Shock", 1);
        assertPermanentCount(playerB, "Hill Giant", 0);
        assertPermanentCount(playerB, "Shivan Dragon", 1);
    }
}
