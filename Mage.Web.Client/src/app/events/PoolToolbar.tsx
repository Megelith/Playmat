import { POOL_SORT_MODES, type PoolColorCounts, type PoolSortMode } from './pool';
import styles from './PoolToolbar.module.css';

const COLOR_PIPS = [
  { key: 'white', symbol: 'w', label: 'White' },
  { key: 'blue', symbol: 'u', label: 'Blue' },
  { key: 'black', symbol: 'b', label: 'Black' },
  { key: 'red', symbol: 'r', label: 'Red' },
  { key: 'green', symbol: 'g', label: 'Green' },
] as const;

// eslint-disable-next-line react-refresh/only-export-components
export function readSortMode(storageKey: string): PoolSortMode {
  try {
    const v = localStorage.getItem(storageKey);
    if (v === 'cost' || v === 'color' || v === 'type' || v === 'creatureCost') return v;
  } catch { /* ignore */ }
  return 'cost';
}

// eslint-disable-next-line react-refresh/only-export-components
export function saveSortMode(storageKey: string, mode: PoolSortMode) {
  try {
    localStorage.setItem(storageKey, mode);
  } catch { /* ignore */ }
}

export function ColorCounters({ counts }: { counts: PoolColorCounts }) {
  return (
    <div className={styles.counts} aria-label="Color counts">
      {COLOR_PIPS.map((pip) => {
        const n = counts[pip.key];
        return (
          <span key={pip.key} className={[styles.countChip, n === 0 ? styles.countZero : ''].join(' ')} title={`${pip.label}: ${n}`}>
            <i className={`ms ms-cost ms-${pip.symbol}`} aria-hidden="true" />
            <b>{n}</b>
          </span>
        );
      })}
      {counts.multi > 0 && (
        <span className={styles.countChip} title={`Multicolor: ${counts.multi}`}>
          <span className={styles.tag}>Multi</span>
          <b>{counts.multi}</b>
        </span>
      )}
      {counts.colorless > 0 && (
        <span className={styles.countChip} title={`Colorless: ${counts.colorless}`}>
          <i className="ms ms-cost ms-c" aria-hidden="true" />
          <b>{counts.colorless}</b>
        </span>
      )}
    </div>
  );
}

export function SortToggle({ mode, onChange }: { mode: PoolSortMode; onChange(mode: PoolSortMode): void }) {
  return (
    <div className={styles.sortGroup} role="group" aria-label="Sort cards by">
      <span className={styles.sortLabel}>Sort:</span>
      {POOL_SORT_MODES.map((opt) => (
        <button
          key={opt.value}
          type="button"
          className={[styles.sortBtn, mode === opt.value ? styles.sortOn : ''].join(' ')}
          aria-pressed={mode === opt.value}
          onClick={() => onChange(opt.value)}
        >
          {opt.label}
        </button>
      ))}
    </div>
  );
}
