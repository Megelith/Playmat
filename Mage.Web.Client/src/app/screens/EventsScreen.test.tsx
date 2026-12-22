import { QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, test, vi } from 'vitest';
import type { TableView } from '../../protocol/generated/views';
import { api } from '../connection';
import { queryClient } from '../queries';
import { useSession } from '../stores/session';
import { EventsScreen } from './EventsScreen';

function tournamentTable(overrides: Partial<TableView>): TableView {
  return {
    tableId: 't-1',
    tableName: "wolfy's sealed",
    gameType: 'Sealed Swiss 3 Rounds',
    additionalInfoShort: 'Wins: 1, Constr.: 20m',
    isTournament: true,
    limited: true,
    seatsInfo: '6/6',
    tableState: 'READY_TO_START',
    tableStateText: 'Waiting to start',
    controllerName: 'wolfy, p2, p3, p4, p5, p6',
    seats: [
      { playerName: 'wolfy' },
      { playerName: 'p2' },
      { playerName: 'p3' },
      { playerName: 'p4' },
      { playerName: 'p5' },
      { playerName: 'p6' },
    ],
    ...overrides,
  };
}

function renderEvents(tables: TableView[], userName: string) {
  useSession.setState({ userName, roomId: 'room-1' });
  queryClient.setQueryData(['tables', 'room-1'], tables);
  return render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter>
        <EventsScreen />
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

describe('EventsScreen', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    queryClient.clear();
  });

  test('lets the host start a full READY_TO_START event from Open to join instead of Under way', async () => {
    const startSpy = vi.spyOn(api, 'tournamentStart').mockResolvedValue(true);
    const ready = tournamentTable({ tableId: 't-ready', tableState: 'READY_TO_START' });
    renderEvents([ready], 'wolfy');

    expect(screen.getByText('Nothing running right now.')).toBeTruthy();
    expect(screen.getByText('Ready to start')).toBeTruthy();

    const startButton = screen.getByRole('button', { name: 'Start' }) as HTMLButtonElement;
    expect(startButton.disabled).toBe(false);
    expect(screen.getByRole('button', { name: 'Close' })).toBeTruthy();

    fireEvent.click(startButton);
    await waitFor(() => expect(startSpy).toHaveBeenCalledWith('room-1', 't-ready'));
  });

  test('disables Start for host while WAITING and shows Leave for seated guests', () => {
    const waiting = tournamentTable({
      tableId: 't-wait',
      tableState: 'WAITING',
      tableStateText: 'Waiting (2/6)',
      seatsInfo: '2/6',
      controllerName: 'wolfy, p2',
      seats: [{ playerName: 'wolfy' }, { playerName: 'p2' }, {}, {}, {}, {}],
    });

    const { unmount } = renderEvents([waiting], 'wolfy');
    expect((screen.getByRole('button', { name: 'Start' }) as HTMLButtonElement).disabled).toBe(true);
    unmount();

    renderEvents([waiting], 'p2');
    expect(screen.getByRole('button', { name: 'Leave' })).toBeTruthy();
    expect(screen.queryByRole('button', { name: 'Start' })).toBeNull();
  });

  test('allows mixing human and AI seats when hosting an event', async () => {
    vi.spyOn(api, 'getExpansionSets').mockResolvedValue([
      { setCode: 'FDN', name: 'Foundations', hasBoosters: true, releaseDate: 20241115 },
    ]);
    const createSpy = vi.spyOn(api, 'roomCreateTournament').mockResolvedValue({ tableId: 't-mix' });
    const joinSpy = vi.spyOn(api, 'roomJoinTournament').mockResolvedValue(true);
    const startSpy = vi.spyOn(api, 'tournamentStart').mockResolvedValue(true);

    queryClient.setQueryData(['serverState'], {
      tournamentTypes: [{ name: 'Booster Draft Elimination', elimination: true }, { name: 'Booster Draft Swiss', elimination: false }],
      deckTypes: ['Limited'],
    });
    renderEvents([], 'wolfy');

    fireEvent.click(screen.getByRole('button', { name: 'Host an event' }));
    const playersSelect = await screen.findByLabelText('Players') as HTMLSelectElement;
    fireEvent.change(playersSelect, { target: { value: '4' } });
    const aiSelect = screen.getByLabelText('AI players') as HTMLSelectElement;
    fireEvent.change(aiSelect, { target: { value: '2' } });

    expect(screen.getByText('AI players join right away; 1 seat stays open for other humans.')).toBeTruthy();
    fireEvent.click(screen.getByRole('button', { name: 'Open event' }));

    await waitFor(() => expect(createSpy).toHaveBeenCalledTimes(1));
    expect(createSpy.mock.calls[0][1].playerTypes).toEqual(['HUMAN', 'HUMAN', 'COMPUTER_MAD', 'COMPUTER_MAD']);
    await waitFor(() => expect(joinSpy).toHaveBeenCalledTimes(3));
    expect(joinSpy.mock.calls[0][2]).toBe('wolfy');
    expect(joinSpy.mock.calls[0][3]).toBe('HUMAN');
    expect(joinSpy.mock.calls[1][2]).toBe('Bot 1');
    expect(joinSpy.mock.calls[1][3]).toBe('COMPUTER_MAD');
    expect(joinSpy.mock.calls[2][2]).toBe('Bot 2');
    expect(joinSpy.mock.calls[2][3]).toBe('COMPUTER_MAD');
    expect(startSpy).not.toHaveBeenCalled();
  });
});
