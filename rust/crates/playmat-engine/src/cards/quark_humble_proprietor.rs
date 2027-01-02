//! Quark, Humble Proprietor: "You can't sacrifice Treasure tokens."

use super::*;

pub const HANDLERS: &[Handler] =
    &[Handler::rule("QuarkHumbleProprietor.QuarkHumbleProprietorEffect", Rule::CantSacrifice(cant_sacrifice))];

fn cant_sacrifice(game: &Game, cx: &StaticCx, id: ObjId, cause_controller: Option<Seat>) -> bool {
    let o = game.obj(id);
    o.zone == Zone::Battlefield
        && o.controller == cx.controller
        && cause_controller == Some(cx.controller)
        && o.token
        && game.has_subtype(id, "Treasure")
}
