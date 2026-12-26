package org.mage.test.cards.single.mbc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author playmat
 */
public class OlindaTheObliviousTest extends CardTestPlayerBase {

    @Test
    public void test_EntersPutsOdorCounterAndPersistsAfterOlindaLeaves() {
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 4);
        addCard(Zone.HAND, playerA, "Olinda the Oblivious");
        addCard(Zone.HAND, playerA, "Murder"); // {1}{B}{B}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);

        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");

        // Turn 1: cast Olinda, put odor counter on Grizzly Bears, then destroy Olinda
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Olinda the Oblivious");
        addTarget(playerA, "Grizzly Bears");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Murder", "Olinda the Oblivious");

        // Turn 2: playerB's upkeep -> Grizzly Bears still has odor counter and makes playerB lose 2 life
        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Olinda the Oblivious", 1);
        assertCounterCount(playerB, "Grizzly Bears", CounterType.ODOR, 1);
        assertLife(playerB, 18);
    }
}
