import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { ItineraryResponse } from '../types/tourism';
import { tourismApi } from '../services/tourismApi';

interface ItineraryState {
  activePlan: ItineraryResponse | null;
  history: ItineraryResponse[];
  isGenerating: boolean;
  selectedDay: number;
  error: string | null;
  setPlan: (plan: ItineraryResponse) => void;
  selectDay: (dayNumber: number) => void;
  generateItinerary: (tripPreferenceId: number, constraintOverride?: string) => Promise<ItineraryResponse>;
  clearPlan: () => void;
}

export const useItineraryStore = create<ItineraryState>()(
  persist(
    (set) => ({
      activePlan: null,
      history: [],
      isGenerating: false,
      selectedDay: 1,
      error: null,
      setPlan: (plan) =>
        set((state) => ({
          activePlan: plan,
          selectedDay: 1,
          history: state.history.some((h) => h.itineraryPlanId === plan.itineraryPlanId)
            ? state.history
            : [plan, ...state.history],
        })),
      selectDay: (dayNumber) => set({ selectedDay: dayNumber }),
      generateItinerary: async (tripPreferenceId, constraintOverride) => {
        set({ isGenerating: true, error: null });
        try {
          const plan = await tourismApi.generateItinerary({
            tripPreferenceId,
            constraintOverride: constraintOverride?.trim() || undefined,
          });
          set((state) => ({
            activePlan: plan,
            selectedDay: 1,
            isGenerating: false,
            history: [plan, ...state.history.filter((h) => h.itineraryPlanId !== plan.itineraryPlanId)],
          }));
          return plan;
        } catch (err: any) {
          const msg = err.message || 'Failed to generate itinerary';
          set({ error: msg, isGenerating: false });
          throw err;
        }
      },
      clearPlan: () => set({ activePlan: null, selectedDay: 1, error: null }),
    }),
    {
      name: 'wanderai-itinerary',
    }
  )
);
