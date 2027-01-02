//! The Wrath of Khan:
//! I — This Saga deals 4 damage to target creature an opponent controls. At the beginning of the next combat this turn,
//! gain control of that creature until end of turn. Untap it. It gains haste until end of turn.
//! II — You may exile a card from your hand. If you do, draw a card.
//! III — Each opponent sacrifices a nontoken permanent of their choice.

use super::*;

pub const HANDLERS: &[Handler] =
    &[Handler::effect("TheWrathOfKhan.TheWrathOfKhanCreateDelayedEffect", create_delayed)];

fn create_delayed(game: &mut Game, _d: &mut dyn Decider, cx: &EffectCx) -> Option<()> {
    let you = cx.controller();
    let Some(target) = cx.obj(0) else { return Some(()) };
    if game.obj(target).zone != Zone::Battlefield {
        return Some(());
    }
    let ability: AbilityDef = serde_json::from_value(serde_json::json!({
        "class": "TriggeredAbility",
        "on": {"e": "step_begins", "step": "combat", "who": "any"},
        "effects": [
            {"class": "GainControlTargetEffect", "duration": "EndOfTurn"},
            {"class": "UntapTargetEffect"},
            {"class": "GainAbilityTargetEffect", "ability": {"class": "HasteAbility"}, "duration": "EndOfTurn"}
        ],
        "rule": "At the beginning of the next combat this turn, gain control of that creature until end of turn. Untap it. It gains haste until end of turn."
    }))
    .expect("TheWrathOfKhan delayed trigger");
    let mut def = (*game.obj(cx.source_id()).def).clone();
    def.abilities = vec![ability];
    let holder = game.create_obj(Arc::new(def), you, Zone::Command);
    game.obj_mut(holder).trigger_order = (1 << 32) + holder.0 as u64;
    let zcc = game.obj(target).zcc;
    game.delayed_triggers.push(crate::state::DelayedTrigger {
        holder,
        source: cx.source,
        targets: vec![vec![Target::Obj(target)]],
        target_zcc: vec![vec![zcc]],
        end_of_turn: true,
        until_end_of_next_turn: None,
        until_your_next_turn: None,
        once: true,
    });
    Some(())
}
