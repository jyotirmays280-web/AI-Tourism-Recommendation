import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { TripContextResponse } from '../types/tourism';

interface PreferenceState {
  currentPreference: TripContextResponse | null;
  savedPreferences: TripContextResponse[];
  apiKey: string;
  setPreference: (pref: TripContextResponse) => void;
  savePreference: (pref: TripContextResponse) => void;
  setApiKey: (key: string) => void;
  clearPreference: () => void;
}

export const usePreferenceStore = create<PreferenceState>()(
  persist(
    (set) => ({
      currentPreference: null,
      savedPreferences: [],
      apiKey: 'demo-tourism-key',
      setPreference: (pref) =>
        set((state) => ({
          currentPreference: pref,
          savedPreferences: state.savedPreferences.some((p) => p.tripPreferenceId === pref.tripPreferenceId)
            ? state.savedPreferences
            : [pref, ...state.savedPreferences],
        })),
      savePreference: (pref) =>
        set((state) => ({
          savedPreferences: [pref, ...state.savedPreferences.filter((p) => p.tripPreferenceId !== pref.tripPreferenceId)],
        })),
      setApiKey: (apiKey) => set({ apiKey }),
      clearPreference: () => set({ currentPreference: null }),
    }),
    {
      name: 'wanderai-preferences',
    }
  )
);
