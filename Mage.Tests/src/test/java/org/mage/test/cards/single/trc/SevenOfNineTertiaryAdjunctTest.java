package org.mage.test.cards.single.trc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author playmat
 */
public class SevenOfNineTertiaryAdjunctTest extends CardTestPlayerBase {

    @Test
    public void test_DiscardNonland_AddsTwoChargeCounters() {
        addCard(Zone.BATTLEFIELD, playerA, "Seven of Nine, Tertiary Adjunct");
        addCard(Zone.BATTLEFIELD, playerA, "Everflowing Chalice");
        addCard(Zone.HAND, playerA, "Shock");

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "<i>That Is Irrelevant</i>");
        setChoice(playerA, "Shock"); // discard nonland
        addTarget(playerA, "Everflowing Chalice"); // reflexive trigger target

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertGraveyardCount(playerA, "Shock", 1);
        assertCounterCount(playerA, "Everflowing Chalice", CounterType.CHARGE, 2);
    }

    @Test
    public void test_DiscardLand_DoesNotTriggerChargeCounters() {
        addCard(Zone.BATTLEFIELD, playerA, "Seven of Nine, Tertiary Adjunct");
        addCard(Zone.BATTLEFIELD, playerA, "Everflowing Chalice");
        addCard(Zone.HAND, playerA, "Island");

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "<i>That Is Irrelevant</i>");
        setChoice(playerA, "Island"); // discard land

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertGraveyardCount(playerA, "Island", 1);
        assertCounterCount(playerA, "Everflowing Chalice", CounterType.CHARGE, 0);
    }
}
