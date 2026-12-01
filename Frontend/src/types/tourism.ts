export interface TripPreferenceRequest {
  destination: string;
  dayCount: number;
  interests: string[];
  budgetBand: string;
  travellerType: string;
  mobilityNeeds: string[];
  languagePreference: string;
}

export interface TripContextResponse {
  tripPreferenceId: number;
  destination: string;
  dayCount: number;
  interests: string[];
  budgetBand: string;
  travellerType: string;
  mobilityNeeds: string[];
  languagePreference: string;
}

export interface ItineraryGenerateRequest {
  tripPreferenceId: number;
  constraintOverride?: string;
}

export interface RecommendationResponse {
  attractionId: number;
  name: string;
  category: string;
  indicativeDurationMinutes: number;
  accessibilityNotes?: string;
  reasonForRecommendation?: string;
  sourceIds: string[];
  isMock: boolean;
}

export interface DayPlan {
  dayNumber: number;
  items: RecommendationResponse[];
  estimatedTotalMinutes: number;
}

export interface ItineraryResponse {
  itineraryPlanId: number;
  destination: string;
  days: DayPlan[];
  containsMockData: boolean;
}

export interface ChatQueryRequest {
  question: string;
  destinationId?: number;
  category?: string;
}

export interface ChatAnswerResponse {
  answer: string;
  sourceIds: string[];
  isMock: boolean;
  lowConfidenceCaveat: boolean;
  audioUrl?: string | null;
}

export interface FeedbackRequest {
  tripPreferenceId: number;
  rating: number;
  category: string;
  comments: string;
}

export interface FeedbackAckResponse {
  feedbackId: number | null;
  recorded: boolean;
  message: string;
}

export interface InsightsSummaryResponse {
  totalFeedbackCount: number;
  averageRating: number;
  feedbackCountByCategory: Record<string, number>;
  topReportedIssues: string[];
  retrievalHitRate: number;
  mockDataDisclosureRate: number;
}

export interface ChatMessage {
  id: string;
  sender: 'user' | 'assistant';
  text: string;
  citations?: string[];
  lowConfidence?: boolean;
  isMock?: boolean;
  audioUrl?: string | null;
  timestamp: string;
}
