package mage.cards.t;

import mage.abilities.Ability;
import mage.abilities.DelayedTriggeredAbility;
import mage.abilities.common.SagaAbility;
import mage.abilities.costs.common.ExileFromHandCost;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.DamageTargetEffect;
import mage.abilities.effects.common.DoIfCostPaid;
import mage.abilities.effects.common.DrawCardSourceControllerEffect;
import mage.abilities.effects.common.SacrificeOpponentsEffect;
import mage.abilities.effects.common.UntapTargetEffect;
import mage.abilities.effects.common.continuous.GainAbilityTargetEffect;
import mage.abilities.effects.common.continuous.GainControlTargetEffect;
import mage.abilities.keyword.HasteAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.*;
import mage.filter.FilterPermanent;
import mage.filter.predicate.permanent.TokenPredicate;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.game.permanent.Permanent;
import mage.target.common.TargetCardInHand;
import mage.target.common.TargetOpponentsCreaturePermanent;
import mage.target.targetpointer.FixedTarget;

import java.util.UUID;

/**
 * @author playmat
 */
public final class TheWrathOfKhan extends CardImpl {

    private static final FilterPermanent filter = new FilterPermanent("nontoken permanent");

    static {
        filter.add(TokenPredicate.FALSE);
    }

    public TheWrathOfKhan(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ENCHANTMENT}, "{2}{R}");

        this.subtype.add(SubType.SAGA);

        SagaAbility sagaAbility = new SagaAbility(this);

        // I -- This Saga deals 4 damage to target creature an opponent controls. At the beginning of the next combat this turn, gain control of that creature until end of turn. Untap it. It gains haste until end of turn.
        sagaAbility.addChapterEffect(
                this,
                SagaChapter.CHAPTER_I,
                SagaChapter.CHAPTER_I,
                ability -> {
                    ability.addEffect(new DamageTargetEffect(4));
                    ability.addEffect(new TheWrathOfKhanCreateDelayedEffect());
                    ability.addTarget(new TargetOpponentsCreaturePermanent());
                }
        );

        // II -- You may exile a card from your hand. If you do, draw a card.
        sagaAbility.addChapterEffect(
                this,
                SagaChapter.CHAPTER_II,
                new DoIfCostPaid(
                        new DrawCardSourceControllerEffect(1),
                        new ExileFromHandCost(new TargetCardInHand())
                )
        );

        // III -- Each opponent sacrifices a nontoken permanent of their choice.
        sagaAbility.addChapterEffect(
                this,
                SagaChapter.CHAPTER_III,
                new SacrificeOpponentsEffect(filter)
        );

        this.addAbility(sagaAbility);
    }

    private TheWrathOfKhan(final TheWrathOfKhan card) {
        super(card);
    }

    @Override
    public TheWrathOfKhan copy() {
        return new TheWrathOfKhan(this);
    }
}

class TheWrathOfKhanCreateDelayedEffect extends OneShotEffect {

    TheWrathOfKhanCreateDelayedEffect() {
        super(Outcome.GainControl);
        staticText = "At the beginning of the next combat this turn, gain control of that creature until end of turn. Untap it. It gains haste until end of turn";
    }

    private TheWrathOfKhanCreateDelayedEffect(final TheWrathOfKhanCreateDelayedEffect effect) {
        super(effect);
    }

    @Override
    public TheWrathOfKhanCreateDelayedEffect copy() {
        return new TheWrathOfKhanCreateDelayedEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Permanent target = game.getPermanent(source.getFirstTarget());
        if (target == null) {
            return false;
        }
        DelayedTriggeredAbility delayed = new TheWrathOfKhanDelayedTriggeredAbility();
        delayed.getEffects().setTargetPointer(new FixedTarget(target, game));
        game.addDelayedTriggeredAbility(delayed, source);
        return true;
    }
}

class TheWrathOfKhanDelayedTriggeredAbility extends DelayedTriggeredAbility {

    TheWrathOfKhanDelayedTriggeredAbility() {
        super(new GainControlTargetEffect(Duration.EndOfTurn), Duration.EndOfTurn, true, false);
        this.addEffect(new UntapTargetEffect());
        this.addEffect(new GainAbilityTargetEffect(HasteAbility.getInstance(), Duration.EndOfTurn));
    }

    private TheWrathOfKhanDelayedTriggeredAbility(final TheWrathOfKhanDelayedTriggeredAbility ability) {
        super(ability);
    }

    @Override
    public TheWrathOfKhanDelayedTriggeredAbility copy() {
        return new TheWrathOfKhanDelayedTriggeredAbility(this);
    }

    @Override
    public boolean checkEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.BEGIN_COMBAT_STEP_PRE;
    }

    @Override
    public boolean checkTrigger(GameEvent event, Game game) {
        return true;
    }

    @Override
    public String getRule() {
        return "At the beginning of the next combat this turn, gain control of that creature until end of turn. Untap it. It gains haste until end of turn.";
    }
}
