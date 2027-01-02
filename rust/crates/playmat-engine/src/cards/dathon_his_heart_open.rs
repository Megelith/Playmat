//! Dathon, His Heart Open:
//! "Whenever you cast an enchantment spell, draw a card. If it's a Saga spell, Dathon deals 2 damage to each opponent.
//! {2}: Choose a counter on target enchantment you control. Put another counter of that kind on it. Activate only as a
//! sorcery."

use super::*;

pub const HANDLERS: &[Handler] = &[
    Handler::effect("DathonHisHeartOpen.DathonHisHeartOpenDrawAndDamageEffect", draw_and_damage),
    Handler::effect("DathonHisHeartOpen.DathonHisHeartOpenCounterEffect", duplicate_counter),
];

fn draw_and_damage(game: &mut Game, _d: &mut dyn Decider, cx: &EffectCx) -> Option<()> {
    let you = cx.controller();
    draw(game, you, 1);
    let is_saga = cx.obj(0).is_some_and(|spell_id| {
        game.obj(spell_id).def.has_subtype("Saga")
    });
    if is_saga {
        for opp in game.opponents_of(you) {
            deal_damage(game, cx.source_id(), Target::Player(opp), 2, false);
        }
    }
    Some(())
}

fn duplicate_counter(game: &mut Game, d: &mut dyn Decider, cx: &EffectCx) -> Option<()> {
    let you = cx.controller();
    let Some(perm) = cx.obj(0) else { return Some(()) };
    if game.obj(perm).zone != Zone::Battlefield {
        return Some(());
    }
    let kinds: Vec<String> = game
        .obj(perm)
        .counters
        .iter()
        .filter(|(_, n)| *n > 0)
        .map(|(k, _)| k.clone())
        .collect();
    if kinds.is_empty() {
        return Some(());
    }
    let chosen = if kinds.len() == 1 {
        kinds[0].clone()
    } else {
        let q = Query::Choice { message: "Choose a counter type to add".into(), choices: kinds.clone() };
        loop {
            match ask(game, d, you, &q) {
                Answer::Text(t) if kinds.contains(&t) => break t,
                Answer::Stop => return None,
                _ => {}
            }
            if d.stopped() {
                return None;
            }
        }
    };
    add_counters_by(game, perm, &chosen, 1, Some(you));
    Some(())
}
