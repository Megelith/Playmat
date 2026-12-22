import { QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, test, vi } from 'vitest';
import { api } from '../connection';
import { queryClient } from '../queries';
import { useEvents } from '../stores/events';
import { useGames } from '../stores/games';
import { useSession } from '../stores/session';
import { useToasts } from '../stores/toasts';
import { EventScreen } from './EventScreen';

function renderEvent(tournamentId = 'tourney-1') {
  useSession.setState({ userName: 'Megelith', roomId: 'room-1' });
  queryClient.setQueryData(['tournament', tournamentId], {
    tournamentName: "Megelith's draft",
    tournamentType: 'Booster Draft Swiss',
    tournamentState: 'DUELING',
    players: [
      { name: 'Megelith', points: 0, results: '0-1', state: 'WAITING' },
      { name: 'supergas', points: 0, results: '', state: 'DUELING' },
      { name: 'Bot 1', points: 0, results: '', state: 'DUELING' },
    ],
    rounds: [
      {
        roundNumber: 1,
        games: [
          { matchId: 'm-1', players: 'Megelith - Bot 2', state: 'Finished', result: 'Bot 2 won' },
          { matchId: 'm-2', gameId: 'g-friend', players: 'supergas - Bot 1', state: 'Dueling' },
        ],
      },
    ],
  });

  return render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter initialEntries={[`/event/${tournamentId}`]}>
        <Routes>
          <Route path="/event/:tournamentId" element={<EventScreen />} />
          <Route path="/game/:gameId" element={<div>Watching game route</div>} />
        </Routes>
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

describe('EventScreen', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    queryClient.clear();
    for (const id of Object.keys(useGames.getState().sessions)) {
      useGames.getState().forget(id);
    }
    useEvents.setState({ currentTournamentId: null, tournaments: {} });
    useToasts.setState({ toasts: [] });
  });

  test('opens a watch session, calls gameWatchStart, and navigates when clicking Watch', async () => {
    const watchSpy = vi.spyOn(api, 'gameWatchStart').mockResolvedValue(true);
    renderEvent('tourney-1');

    fireEvent.click(screen.getByRole('button', { name: 'Watch' }));

    await waitFor(() => expect(screen.getByText('Watching game route')).toBeTruthy());
    expect(watchSpy).toHaveBeenCalledWith('g-friend');
    expect(useGames.getState().sessions['g-friend']?.getState().mode).toBe('watch');
    expect(useEvents.getState().currentTournamentId).toBe('tourney-1');
  });

  test('forgets the session and notifies when gameWatchStart returns false', async () => {
    vi.spyOn(api, 'gameWatchStart').mockResolvedValue(false);
    renderEvent('tourney-1');

    fireEvent.click(screen.getByRole('button', { name: 'Watch' }));

    await waitFor(() => expect(useToasts.getState().toasts.length).toBe(1));
    expect(useGames.getState().sessions['g-friend']).toBeUndefined();
    expect(screen.queryByText('Watching game route')).toBeNull();
  });
});
