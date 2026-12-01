import { api } from './api';
import type {
  TripPreferenceRequest,
  TripContextResponse,
  ItineraryGenerateRequest,
  ItineraryResponse,
  RecommendationResponse,
  ChatQueryRequest,
  ChatAnswerResponse,
  FeedbackRequest,
  FeedbackAckResponse,
  InsightsSummaryResponse,
} from '../types/tourism';

export const tourismApi = {
  async captureTripPreference(data: TripPreferenceRequest): Promise<TripContextResponse> {
    const res = await api.post<TripContextResponse>('/trip-preferences', data);
    return res.data;
  },

  async getTripPreference(id: number): Promise<TripContextResponse> {
    const res = await api.get<TripContextResponse>(`/trip-preferences/${id}`);
    return res.data;
  },

  async generateItinerary(data: ItineraryGenerateRequest): Promise<ItineraryResponse> {
    const res = await api.post<ItineraryResponse>('/itinerary/generate', data);
    return res.data;
  },

  async getAttractions(
    destination: string,
    category?: string,
    interest?: string,
    accessibleOnly?: boolean
  ): Promise<RecommendationResponse[]> {
    const params = new URLSearchParams();
    params.set('destination', destination);
    if (category) params.set('category', category);
    if (interest) params.set('interest', interest);
    if (accessibleOnly !== undefined) params.set('accessibleOnly', String(accessibleOnly));

    const res = await api.get<RecommendationResponse[]>(`/attractions?${params.toString()}`);
    return res.data;
  },

  async queryChat(data: ChatQueryRequest): Promise<ChatAnswerResponse> {
    const res = await api.post<ChatAnswerResponse>('/chat/query', data);
    return res.data;
  },

  async submitFeedback(data: FeedbackRequest): Promise<FeedbackAckResponse> {
    const res = await api.post<FeedbackAckResponse>('/feedback', data);
    return res.data;
  },

  async getInsightsSummary(): Promise<InsightsSummaryResponse> {
    const res = await api.get<InsightsSummaryResponse>('/insights/summary');
    return res.data;
  },
};
