import type { CardView, SimpleCardView } from '../../protocol/generated/views';
import type { DeckCardInfo } from '../../core/decks/types';
import { entryKey, groupOf } from '../decks/deckModel';

/** Server card summaries carry the card name too (see the bridge's JSON codec). */
export type PoolCard = SimpleCardView & { name?: string };

export type PoolSortMode = 'cost' | 'color' | 'type' | 'creatureCost';

export const POOL_SORT_MODES: readonly { value: PoolSortMode; label: string }[] = [
  { value: 'cost', label: 'Cost' },
  { value: 'color', label: 'Color' },
  { value: 'type', label: 'Type' },
  { value: 'creatureCost', label: 'Creatures / Spells' },
];

export interface PoolColorCounts {
  white: number;
  blue: number;
  black: number;
  red: number;
  green: number;
  multi: number;
  colorless: number;
  lands: number;
}

export function poolEntry(card: PoolCard): DeckCardInfo {
  return { cardName: card.name ?? '', setCode: card.expansionSetCode ?? '', cardNumber: card.cardNumber ?? '', amount: 1 };
}

export function poolKey(card: PoolCard): string {
  return entryKey(poolEntry(card));
}

/** What a card face needs to draw, from a summary plus looked-up details when available. */
export function faceOf(card: PoolCard, info: ReadonlyMap<string, CardView>): CardView {
  return { ...(info.get(poolKey(card)) ?? {}), ...card, name: card.name };
}

function byCostThenName(info: ReadonlyMap<string, CardView>) {
  return (a: PoolCard, b: PoolCard) => {
    const da = info.get(poolKey(a));
    const db = info.get(poolKey(b));
    const ma = da?.manaValue ?? 0;
    const mb = db?.manaValue ?? 0;
    if (ma !== mb) return ma - mb;
    return (a.name ?? '').localeCompare(b.name ?? '');
  };
}

const COLOR_BUCKETS = [
  { key: 'white', label: 'White' },
  { key: 'blue', label: 'Blue' },
  { key: 'black', label: 'Black' },
  { key: 'red', label: 'Red' },
  { key: 'green', label: 'Green' },
  { key: 'multi', label: 'Multicolor' },
  { key: 'colorless', label: 'Colorless' },
  { key: 'lands', label: 'Lands' },
] as const;

const TYPE_BUCKETS = [
  { key: 'creatures', label: 'Creatures' },
  { key: 'instants', label: 'Instants' },
  { key: 'sorceries', label: 'Sorceries' },
  { key: 'enchantments', label: 'Enchantments' },
  { key: 'artifacts', label: 'Artifacts' },
  { key: 'planeswalkers', label: 'Planeswalkers' },
  { key: 'other', label: 'Other' },
  { key: 'lands', label: 'Lands' },
] as const;

/** Count nonland cards in each color they have (multicolor adds +1 to each of its colors and +1 to multi). */
export function countPoolColors(cards: PoolCard[], info: ReadonlyMap<string, CardView>): PoolColorCounts {
  const counts: PoolColorCounts = { white: 0, blue: 0, black: 0, red: 0, green: 0, multi: 0, colorless: 0, lands: 0 };
  for (const card of cards) {
    const details = info.get(poolKey(card));
    if (details && groupOf(details) === 'lands') {
      counts.lands++;
      continue;
    }
    const c = details?.color;
    let hits = 0;
    if (c?.white) { counts.white++; hits++; }
    if (c?.blue) { counts.blue++; hits++; }
    if (c?.black) { counts.black++; hits++; }
    if (c?.red) { counts.red++; hits++; }
    if (c?.green) { counts.green++; hits++; }
    if (hits >= 2) counts.multi++;
    else if (hits === 0) counts.colorless++;
  }
  return counts;
}

/** Group cards into columns by cost, color, card type, or creature/spell + cost. */
export function curveColumns(
  cards: PoolCard[],
  info: ReadonlyMap<string, CardView>,
  mode: PoolSortMode = 'cost',
): { label: string; cards: PoolCard[] }[] {
  if (mode === 'color') {
    const map = new Map<string, PoolCard[]>(COLOR_BUCKETS.map((b) => [b.key, []]));
    for (const card of cards) {
      const details = info.get(poolKey(card));
      if (details && groupOf(details) === 'lands') {
        map.get('lands')!.push(card);
        continue;
      }
      const c = details?.color;
      const active = (['white', 'blue', 'black', 'red', 'green'] as const).filter((k) => Boolean(c?.[k]));
      const bucket = active.length >= 2 ? 'multi' : active.length === 1 ? active[0] : 'colorless';
      map.get(bucket)!.push(card);
    }
    const cmp = byCostThenName(info);
    return COLOR_BUCKETS
      .map((b) => ({ label: b.label, cards: map.get(b.key)!.sort(cmp) }))
      .filter((col) => col.cards.length > 0);
  }

  if (mode === 'type') {
    const map = new Map<string, PoolCard[]>(TYPE_BUCKETS.map((b) => [b.key, []]));
    for (const card of cards) {
      const details = info.get(poolKey(card));
      const g = details ? groupOf(details) : 'other';
      const bucket = map.has(g) ? g : 'other';
      map.get(bucket)!.push(card);
    }
    const cmp = byCostThenName(info);
    return TYPE_BUCKETS
      .map((b) => ({ label: b.label, cards: map.get(b.key)!.sort(cmp) }))
      .filter((col) => col.cards.length > 0);
  }

  if (mode === 'creatureCost') {
    const creatures: PoolCard[][] = Array.from({ length: 8 }, () => []);
    const spells: PoolCard[][] = Array.from({ length: 8 }, () => []);
    const lands: PoolCard[] = [];
    for (const card of cards) {
      const details = info.get(poolKey(card));
      if (details && groupOf(details) === 'lands') {
        lands.push(card);
        continue;
      }
      const mv = Math.min(7, details?.manaValue ?? 0);
      if (details && groupOf(details) === 'creatures') creatures[mv].push(card);
      else spells[mv].push(card);
    }
    const cols: { label: string; cards: PoolCard[] }[] = [];
    creatures.forEach((col, i) => {
      if (col.length > 0) cols.push({ label: `Creatures ${i === 7 ? '7+' : i}`, cards: col });
    });
    spells.forEach((col, i) => {
      if (col.length > 0) cols.push({ label: `Spells ${i === 7 ? '7+' : i}`, cards: col });
    });
    if (lands.length > 0) cols.push({ label: 'Lands', cards: lands });
    return cols;
  }

  const columns: PoolCard[][] = Array.from({ length: 9 }, () => []);
  for (const card of cards) {
    const details = info.get(poolKey(card));
    if (details && groupOf(details) === 'lands') columns[8].push(card);
    else columns[Math.min(7, details?.manaValue ?? 0)].push(card);
  }
  return columns
    .map((column, index) => ({ label: index === 8 ? 'Lands' : index === 7 ? '7+' : String(index), cards: column }))
    .filter((column) => column.cards.length > 0);
}
