import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { ChatMessage } from '../types/tourism';
import { tourismApi } from '../services/tourismApi';

interface ChatState {
  messages: ChatMessage[];
  isLoading: boolean;
  error: string | null;
  sendQuery: (question: string, destinationId?: number, category?: string) => Promise<void>;
  clearMessages: () => void;
}

export const useChatStore = create<ChatState>()(
  persist(
    (set) => ({
      messages: [
        {
          id: 'welcome-1',
          sender: 'assistant',
          text: 'Namaste & Welcome! I am your AI Travel Companion for India. Ask me about opening times, hidden architectural gems, cultural etiquette, or local culinary specialties.',
          timestamp: new Date().toISOString(),
        },
      ],
      isLoading: false,
      error: null,
      sendQuery: async (question, destinationId, category) => {
        const userMsg: ChatMessage = {
          id: `user-${Date.now()}`,
          sender: 'user',
          text: question,
          timestamp: new Date().toISOString(),
        };

        set((state) => ({
          messages: [...state.messages, userMsg],
          isLoading: true,
          error: null,
        }));

        try {
          const resp = await tourismApi.queryChat({
            question,
            destinationId,
            category,
          });

          const assistantMsg: ChatMessage = {
            id: `assistant-${Date.now()}`,
            sender: 'assistant',
            text: resp.answer,
            citations: resp.sourceIds,
            lowConfidence: resp.lowConfidenceCaveat,
            isMock: resp.isMock,
            audioUrl: resp.audioUrl,
            timestamp: new Date().toISOString(),
          };

          set((state) => ({
            messages: [...state.messages, assistantMsg],
            isLoading: false,
          }));
        } catch (err: any) {
          const errMsg = err.message || 'Unable to fetch answer from travel assistant.';
          set((state) => ({
            messages: [
              ...state.messages,
              {
                id: `error-${Date.now()}`,
                sender: 'assistant',
                text: `⚠️ ${errMsg}`,
                timestamp: new Date().toISOString(),
              },
            ],
            isLoading: false,
            error: errMsg,
          }));
          throw err;
        }
      },
      clearMessages: () =>
        set({
          messages: [
            {
              id: 'welcome-reset',
              sender: 'assistant',
              text: 'History cleared. How can I assist your travel plans today?',
              timestamp: new Date().toISOString(),
            },
          ],
          error: null,
        }),
    }),
    {
      name: 'wanderai-chat',
    }
  )
);
