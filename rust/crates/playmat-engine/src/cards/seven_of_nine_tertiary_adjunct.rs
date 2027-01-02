//! Seven of Nine, Tertiary Adjunct: "That Is Irrelevant — {T}: Draw a card, then discard a card. When you discard a
//! nonland card this way, put two charge counters on up to one target artifact."

use super::*;

pub const HANDLERS: &[Handler] =
    &[Handler::effect("SevenOfNineTertiaryAdjunct.SevenOfNineTertiaryAdjunctEffect", apply)];

fn apply(game: &mut Game, d: &mut dyn Decider, cx: &EffectCx) -> Option<()> {
    let you = cx.controller();
    let (src, zcc) = cx.source;
    draw(game, you, 1);
    let discarded = discard(game, d, you, 1);
    if d.stopped() {
        return None;
    }
    let Some(card) = discarded.first().copied() else {
        return Some(());
    };
    if game.obj(card).def.is(CardType::Land) {
        return Some(());
    }
    let target: TargetDef = serde_json::from_value(serde_json::json!({
        "class": "TargetPermanent",
        "filter": [{"p": "type", "t": "ARTIFACT"}],
        "min": 0,
        "max": 1,
    }))
    .ok()?;
    let effect: EffectDef = serde_json::from_value(serde_json::json!({
        "class": "AddCountersTargetEffect",
        "counter": {"name": "charge", "amount": 2},
    }))
    .ok()?;
    let delayed = Delayed {
        rule: "put two charge counters on up to one target artifact.".into(),
        sacrifice: Vec::new(),
        warp_exile: Vec::new(),
        effects: vec![effect],
        source_zcc: zcc,
        fixed: Vec::new(),
        return_tapped: Vec::new(),
        targets: vec![target],
        condition: None,
    };
    game.pending.push(StackItem { delayed: Some(Arc::new(delayed)), ..StackItem::spell(src, you) });
    Some(())
}
