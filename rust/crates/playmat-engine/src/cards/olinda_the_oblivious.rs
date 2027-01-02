//! Olinda the Oblivious: "Whenever Olinda enters or attacks, for each opponent, put an odor counter on up to one
//! target creature that player controls without an odor counter on it. Each of those creatures has \"At the beginning
//! of your upkeep, you lose 2 life\" for as long as it has an odor counter on it."

use super::*;

pub const HANDLERS: &[Handler] = &[
    Handler::effect("OlindaTheOblivious.OlindaTheObliviousEffect", apply),
    Handler::continuous("OlindaTheOblivious.OlindaTheObliviousGainAbilityEffect", has_odor, Layer::Ability(upkeep_lose))
        .lasting(),
];

fn apply(game: &mut Game, d: &mut dyn Decider, cx: &EffectCx) -> Option<()> {
    let you = cx.controller();
    let opponents = game.opponents_of(you);
    let mut targets = Vec::new();
    for opp in opponents {
        let candidates: Vec<ObjId> = game
            .battlefield
            .iter()
            .copied()
            .filter(|&id| {
                let o = game.obj(id);
                o.controller == opp && game.has_type(id, CardType::Creature) && o.counter("odor") == 0
            })
            .collect();
        if candidates.is_empty() {
            continue;
        }
        let picked = choose_cards(
            game,
            d,
            you,
            &candidates,
            &candidates,
            0,
            1,
            "Choose a creature without an odor counter to put an odor counter on",
        )?;
        for id in picked {
            if game.obj(id).zone == Zone::Battlefield {
                add_counters_by(game, id, "odor", 1, Some(you));
                targets.push(Target::Obj(id));
            }
        }
    }
    if targets.is_empty() {
        return Some(());
    }
    let effect: EffectDef = serde_json::from_value(serde_json::json!({
        "class": "CardEffect",
        "handler": "OlindaTheOblivious.OlindaTheObliviousGainAbilityEffect",
    }))
    .ok()?;
    for t in targets {
        cx.run_on(game, d, std::slice::from_ref(&effect), vec![t]);
    }
    Some(())
}

fn has_odor(game: &Game, cx: &StaticCx, id: ObjId) -> bool {
    cx.target_obj(game, 0) == Some(id)
        && game.obj(id).zone == Zone::Battlefield
        && game.obj(id).counter("odor") >= 1
}

fn upkeep_lose(_game: &Game, _cx: &StaticCx, _id: ObjId) -> Vec<AbilityDef> {
    let ab: AbilityDef = serde_json::from_value(serde_json::json!({
        "class": "TriggeredAbility",
        "on": {"e": "step_begins", "step": "upkeep", "who": "you"},
        "effects": [{"class": "LoseLifeSourceControllerEffect", "amount": 2}],
        "optional": false,
        "rule": "At the beginning of your upkeep, you lose 2 life.",
    }))
    .expect("Olinda upkeep trigger");
    vec![ab]
}
