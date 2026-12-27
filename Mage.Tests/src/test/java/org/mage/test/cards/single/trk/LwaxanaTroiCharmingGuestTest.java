package org.mage.test.cards.single.trk;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author playmat
 */
public class LwaxanaTroiCharmingGuestTest extends CardTestPlayerBase {

    @Test
    public void test_DoublesTriggersWhileTapped_AndStopsWhenUntapped() {
        addCard(Zone.BATTLEFIELD, playerA, "Lwaxana Troi, Charming Guest");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Audacious Thief"); // Whenever Audacious Thief attacks, you draw a card and lose 1 life

        // Turn 1: activate Lwaxana targeting Audacious Thief
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{2}, {T}:", "Audacious Thief");
        attack(1, playerA, "Audacious Thief");
        setChoice(playerA, "Whenever");

        // Turn 3 untap: choose to untap Lwaxana (false to "keep tapped" / true to untap? SkipUntapOptionalAbility asks "Untap Lwaxana?")
        setChoice(playerA, true); // untap Lwaxana
        attack(3, playerA, "Audacious Thief");

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        // Turn 1 attack: 2 triggers -> drew 2, lost 2 life (18)
        // Turn 3 draw: drew 1 -> Turn 3 attack (Lwaxana untapped): 1 trigger -> drew 1, lost 1 life (17)
        // Total: 4 cards in hand, 17 life
        assertLife(playerA, 17);
        assertHandCount(playerA, 4);
    }
}
