package mage.cards.t;

import mage.abilities.Ability;
import mage.abilities.LoyaltyAbility;
import mage.abilities.common.CanBeYourCommanderAbility;
import mage.abilities.common.delayed.ManaSpentDelayedTriggeredAbility;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.CreateDelayedTriggeredAbilityEffect;
import mage.abilities.effects.common.CreateTokenEffect;
import mage.abilities.effects.mana.AddManaOfAnyColorEffect;
import mage.abilities.keyword.RulebreakerAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.filter.FilterPermanent;
import mage.filter.FilterSpell;
import mage.filter.common.FilterControlledEnchantmentPermanent;
import mage.game.Game;
import mage.game.permanent.Permanent;
import mage.game.permanent.token.Gremlin11Token;
import mage.players.Player;
import mage.target.common.TargetOpponent;

import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

/**
 * @author playmat
 */
public final class TheUnluckiestPlaneswalker extends CardImpl {

    private static final FilterSpell auraSpellFilter = new FilterSpell("an Aura spell");

    static {
        auraSpellFilter.add(SubType.AURA.getPredicate());
    }

    public TheUnluckiestPlaneswalker(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.PLANESWALKER}, "{2}{R}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.RULEBREAKER);
        this.setStartingLoyalty(4);

        // Rulebreaker -- A deck with this commander can have Aura cards of any color identity and any basic land cards.
        this.addAbility(RulebreakerAbility.subtypeRuleBreaker(SubType.AURA));

        // +1: Add one mana of any color. When you spend this mana to cast an Aura spell this turn, create a 1/1 red Gremlin creature token.
        LoyaltyAbility plusOne = new LoyaltyAbility(new AddManaOfAnyColorEffect(1), 1);
        plusOne.addEffect(new CreateDelayedTriggeredAbilityEffect(
                new ManaSpentDelayedTriggeredAbility(new CreateTokenEffect(new Gremlin11Token()), auraSpellFilter)
        ));
        this.addAbility(plusOne);

        // -3: Discard your hand, then draw cards equal to twice the number of Auras you control. For each Aura attached to you, attach it to an opponent of your choice.
        this.addAbility(new LoyaltyAbility(new TheUnluckiestPlaneswalkerMinusEffect(), -3));

        // The Unluckiest Planeswalker can be your commander.
        this.addAbility(CanBeYourCommanderAbility.getInstance());
    }

    private TheUnluckiestPlaneswalker(final TheUnluckiestPlaneswalker card) {
        super(card);
    }

    @Override
    public TheUnluckiestPlaneswalker copy() {
        return new TheUnluckiestPlaneswalker(this);
    }
}

class TheUnluckiestPlaneswalkerMinusEffect extends OneShotEffect {

    private static final FilterPermanent auraFilter = new FilterControlledEnchantmentPermanent("Auras you control");

    static {
        auraFilter.add(SubType.AURA.getPredicate());
    }

    TheUnluckiestPlaneswalkerMinusEffect() {
        super(Outcome.DrawCard);
        staticText = "Discard your hand, then draw cards equal to twice the number of Auras you control. "
                + "For each Aura attached to you, attach it to an opponent of your choice";
    }

    private TheUnluckiestPlaneswalkerMinusEffect(final TheUnluckiestPlaneswalkerMinusEffect effect) {
        super(effect);
    }

    @Override
    public TheUnluckiestPlaneswalkerMinusEffect copy() {
        return new TheUnluckiestPlaneswalkerMinusEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player controller = game.getPlayer(source.getControllerId());
        if (controller == null) {
            return false;
        }
        controller.discard(controller.getHand().size(), false, false, source, game);
        int auraCount = game.getBattlefield().count(auraFilter, source.getControllerId(), source, game);
        if (auraCount > 0) {
            controller.drawCards(auraCount * 2, source, game);
        }
        Set<UUID> opponents = game.getOpponents(controller.getId());
        if (opponents.isEmpty()) {
            return true;
        }
        for (UUID attachmentId : new ArrayList<>(controller.getAttachments())) {
            Permanent aura = game.getPermanent(attachmentId);
            if (aura == null || !aura.hasSubtype(SubType.AURA, game)) {
                continue;
            }
            Player chosenOpponent;
            if (opponents.size() == 1) {
                chosenOpponent = game.getPlayer(opponents.iterator().next());
            } else {
                TargetOpponent targetOpponent = new TargetOpponent(true);
                targetOpponent.withChooseHint("to attach " + aura.getName() + " to");
                if (!controller.choose(Outcome.Detriment, targetOpponent, source, game)) {
                    continue;
                }
                chosenOpponent = game.getPlayer(targetOpponent.getFirstTarget());
            }
            if (chosenOpponent != null && controller.removeAttachment(aura, source, game)) {
                chosenOpponent.addAttachment(aura.getId(), source, game);
            }
        }
        return true;
    }
}
