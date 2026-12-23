package org.mage.test.cards.single.trc;

import mage.abilities.keyword.MenaceAbility;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author playmat
 */
public class ExtractionIntegrantTest extends CardTestPlayerBase {

    @Test
    public void test_GrantsMenaceAndBlockerDebuffToArtifactCreatures() {
        addCard(Zone.BATTLEFIELD, playerA, "Extraction Integrant");
        addCard(Zone.BATTLEFIELD, playerA, "Darksteel Myr"); // 0/1 indestructible artifact creature (no flying)
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears"); // non-artifact creature

        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant"); // 3/3
        addCard(Zone.BATTLEFIELD, playerB, "Runeclaw Bear"); // 2/2

        // Darksteel Myr attacks and is blocked by both Hill Giant and Runeclaw Bear (due to menace)
        attack(1, playerA, "Darksteel Myr");
        block(1, playerB, "Hill Giant", "Darksteel Myr");
        block(1, playerB, "Runeclaw Bear", "Darksteel Myr");
        setChoice(playerA, "Whenever");
        setChoiceAmount(playerA, 0, 0);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertAbility(playerA, "Extraction Integrant", new MenaceAbility(false), true);
        assertAbility(playerA, "Darksteel Myr", new MenaceAbility(false), true);
        assertAbility(playerA, "Grizzly Bears", new MenaceAbility(false), false);

        // Both blockers get -1/-1 until end of turn (Darksteel Myr has 0 power, so they survive as 2/2 and 1/1)
        assertPowerToughness(playerB, "Hill Giant", 2, 2);
        assertPowerToughness(playerB, "Runeclaw Bear", 1, 1);
    }
}
