//! Lwaxana Troi, Charming Guest: "You may choose not to untap Lwaxana Troi during your untap step.
//! {2}, {T}: Choose another target creature you control. For as long as Lwaxana Troi remains tapped, if a triggered
//! ability of that creature triggers, that ability triggers an additional time."

use super::*;

pub const HANDLERS: &[Handler] = &[Handler::replacement(
    "LwaxanaTroiCharmingGuest.LwaxanaTroiCharmingGuestReplacementEffect",
    &[EventType::NumberOfTriggers],
    applies,
    replace,
)
.lasting()];

fn applies(game: &Game, cx: &StaticCx, ev: &Event) -> bool {
    let src = game.obj(cx.source);
    src.zone == Zone::Battlefield
        && src.tapped
        && ev.source.is_some()
        && cx.target_obj(game, 0) == ev.source
}

fn replace(_: &mut Game, _: &StaticCx, ev: &mut Event) -> bool {
    ev.amount += 1;
    false
}
