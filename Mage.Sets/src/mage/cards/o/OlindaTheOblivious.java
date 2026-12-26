package mage.cards.o;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.EntersBattlefieldOrAttacksSourceTriggeredAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.effects.ContinuousEffect;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.LoseLifeSourceControllerEffect;
import mage.abilities.effects.common.continuous.GainAbilityTargetEffect;
import mage.abilities.triggers.BeginningOfUpkeepTriggeredAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.*;
import mage.counters.CounterType;
import mage.filter.common.FilterCreaturePermanent;
import mage.filter.predicate.Predicates;
import mage.game.Game;
import mage.game.permanent.Permanent;
import mage.target.Target;
import mage.target.TargetPermanent;
import mage.target.targetadjustment.ForEachPlayerTargetsAdjuster;
import mage.target.targetpointer.FixedTarget;

import java.util.UUID;

/**
 * @author playmat
 */
public final class OlindaTheOblivious extends CardImpl {

    private static final FilterCreaturePermanent filter = new FilterCreaturePermanent("creature that player controls without an odor counter on it");

    static {
        filter.add(Predicates.not(CounterType.ODOR.getPredicate()));
    }

    public OlindaTheOblivious(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{3}{B}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.SKUNK);
        this.subtype.add(SubType.ROGUE);
        this.power = new MageInt(3);
        this.toughness = new MageInt(3);

        // Whenever Olinda enters or attacks, for each opponent, put an odor counter on up to one target creature that player controls without an odor counter on it. Each of those creatures has "At the beginning of your upkeep, you lose 2 life" for as long as it has an odor counter on it.
        Ability ability = new EntersBattlefieldOrAttacksSourceTriggeredAbility(new OlindaTheObliviousEffect());
        ability.addTarget(new TargetPermanent(0, 1, filter, false));
        ability.setTargetAdjuster(new ForEachPlayerTargetsAdjuster(false, true));
        this.addAbility(ability);
    }

    private OlindaTheOblivious(final OlindaTheOblivious card) {
        super(card);
    }

    @Override
    public OlindaTheOblivious copy() {
        return new OlindaTheOblivious(this);
    }
}

class OlindaTheObliviousEffect extends OneShotEffect {

    OlindaTheObliviousEffect() {
        super(Outcome.Detriment);
        staticText = "for each opponent, put an odor counter on up to one target creature that player controls without an odor counter on it. "
                + "Each of those creatures has \"At the beginning of your upkeep, you lose 2 life\" for as long as it has an odor counter on it";
    }

    private OlindaTheObliviousEffect(final OlindaTheObliviousEffect effect) {
        super(effect);
    }

    @Override
    public OlindaTheObliviousEffect copy() {
        return new OlindaTheObliviousEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        boolean applied = false;
        for (Target target : source.getTargets()) {
            for (UUID targetId : target.getTargets()) {
                Permanent creature = game.getPermanent(targetId);
                if (creature == null) {
                    continue;
                }
                creature.addCounters(CounterType.ODOR.createInstance(), source.getControllerId(), source, game);
                ContinuousEffect effect = new OlindaTheObliviousGainAbilityEffect(
                        new BeginningOfUpkeepTriggeredAbility(
                                TargetController.YOU,
                                new LoseLifeSourceControllerEffect(2),
                                false
                        ),
                        Duration.Custom,
                        ""
                );
                effect.setTargetPointer(new FixedTarget(creature, game));
                SimpleStaticAbility gainAbility = new SimpleStaticAbility(effect);
                gainAbility.setSourceId(creature.getId());
                game.addEffect(effect, gainAbility);
                applied = true;
            }
        }
        return applied;
    }
}

class OlindaTheObliviousGainAbilityEffect extends GainAbilityTargetEffect {

    OlindaTheObliviousGainAbilityEffect(Ability ability, Duration duration, String rule) {
        super(ability, duration, rule);
    }

    private OlindaTheObliviousGainAbilityEffect(final OlindaTheObliviousGainAbilityEffect effect) {
        super(effect);
    }

    @Override
    public boolean isInactive(Ability source, Game game) {
        Permanent targetCreature = game.getPermanent(this.getTargetPointer().getFirst(game, source));
        return targetCreature == null || targetCreature.getCounters(game).getCount(CounterType.ODOR) < 1;
    }

    @Override
    public OlindaTheObliviousGainAbilityEffect copy() {
        return new OlindaTheObliviousGainAbilityEffect(this);
    }
}
