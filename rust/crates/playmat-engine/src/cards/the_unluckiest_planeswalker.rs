//! The Unluckiest Planeswalker:
//! "Rulebreaker — A deck with this commander can have Aura cards of any color identity and any basic land cards.
//! +1: Add one mana of any color. When you spend this mana to cast an Aura spell this turn, create a 1/1 red Gremlin
//! creature token.
//! -3: Discard your hand, then draw cards equal to twice the number of Auras you control. For each Aura attached to
//! you, attach it to an opponent of your choice.
//! The Unluckiest Planeswalker can be your commander."

use super::*;

pub const HANDLERS: &[Handler] = &[
    Handler::effect("TheUnluckiestPlaneswalker.PlusOneEffect", plus_one),
    Handler::effect("TheUnluckiestPlaneswalker.TheUnluckiestPlaneswalkerMinusEffect", minus_three),
];

fn plus_one(game: &mut Game, d: &mut dyn Decider, cx: &EffectCx) -> Option<()> {
    let you = cx.controller();
    let add_mana: EffectDef = serde_json::from_value(serde_json::json!({
        "class": "AddManaOfAnyColorEffect",
        "amount": 1,
    }))
    .ok()?;
    cx.run(game, d, std::slice::from_ref(&add_mana));
    if d.stopped() {
        return None;
    }
    let ability: AbilityDef = serde_json::from_value(serde_json::json!({
        "class": "TriggeredAbility",
        "on": {"e": "spell_cast", "filter": [{"p": "subtype", "s": "Aura"}], "who": "you"},
        "effects": [{
            "class": "CreateTokenEffect",
            "amount": 1,
            "token": {
                "abilities": [],
                "class": "Gremlin11Token",
                "colors": ["R"],
                "images": {"AER": 1},
                "name": "Gremlin Token",
                "power": 1,
                "subtypes": ["Gremlin"],
                "toughness": 1,
                "types": ["CREATURE"]
            }
        }],
        "optional": false,
        "rule": "When you spend this mana to cast an Aura spell this turn, create a 1/1 red Gremlin creature token."
    }))
    .expect("TheUnluckiestPlaneswalker +1 delayed trigger");
    let mut def = (*game.obj(cx.source_id()).def).clone();
    def.abilities = vec![ability];
    let holder = game.create_obj(Arc::new(def), you, Zone::Command);
    game.obj_mut(holder).trigger_order = (1 << 32) + holder.0 as u64;
    game.delayed_triggers.push(crate::state::DelayedTrigger {
        holder,
        source: cx.source,
        targets: Vec::new(),
        target_zcc: Vec::new(),
        end_of_turn: true,
        until_end_of_next_turn: None,
        until_your_next_turn: None,
        once: true,
    });
    Some(())
}

fn minus_three(game: &mut Game, d: &mut dyn Decider, cx: &EffectCx) -> Option<()> {
    let you = cx.controller();
    let hand_size = game.player(you).hand.len();
    if hand_size > 0 {
        discard(game, d, you, hand_size as i32);
        if d.stopped() {
            return None;
        }
    }
    let aura_count = game
        .battlefield
        .iter()
        .filter(|&&id| {
            let o = game.obj(id);
            o.controller == you && game.has_type(id, CardType::Enchantment) && game.has_subtype(id, "Aura")
        })
        .count();
    if aura_count > 0 {
        draw(game, you, aura_count * 2);
    }
    let opponents = game.opponents_of(you);
    if opponents.is_empty() {
        return Some(());
    }
    let attached_auras: Vec<ObjId> = game
        .battlefield
        .iter()
        .copied()
        .filter(|&id| {
            game.has_subtype(id, "Aura") && game.obj(id).attached_to_player == Some(you)
        })
        .collect();
    for aura in attached_auras {
        if game.obj(aura).zone != Zone::Battlefield {
            continue;
        }
        let chosen = if opponents.len() == 1 {
            opponents[0]
        } else {
            let labels: Vec<String> = opponents.iter().map(|s| format!("Seat {}", s + 1)).collect();
            let q = Query::Choice {
                message: format!("Choose an opponent to attach {} to", game.obj(aura).name()),
                choices: labels.clone(),
            };
            let picked = loop {
                match ask(game, d, you, &q) {
                    Answer::Text(t) => {
                        if let Some(pos) = labels.iter().position(|l| l == &t) {
                            break opponents[pos];
                        }
                    }
                    Answer::Stop => return None,
                    _ => {}
                }
                if d.stopped() {
                    return None;
                }
            };
            picked
        };
        game.obj_mut(aura).attached_to_player = Some(chosen);
    }
    Some(())
}
