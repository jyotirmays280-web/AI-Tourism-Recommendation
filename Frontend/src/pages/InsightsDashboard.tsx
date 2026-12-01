import React, { useState, useEffect } from 'react';
import {
  BarChart3,
  Star,
  CheckCircle2,
  AlertTriangle,
  RotateCcw,
  ShieldCheck,
  TrendingUp,
  MessageSquare,
  Activity,
} from 'lucide-react';
import { tourismApi } from '../services/tourismApi';
import type { InsightsSummaryResponse } from '../types/tourism';
import toast from 'react-hot-toast';

export const InsightsDashboard: React.FC = () => {
  const [data, setData] = useState<InsightsSummaryResponse | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);

  const fetchInsights = async () => {
    setIsLoading(true);
    try {
      const summary = await tourismApi.getInsightsSummary();
      setData(summary);
    } catch (err: any) {
      toast.error(err.message || 'Unable to fetch insights summary');
      // Graceful fallback dummy if database has 0 rows yet
      setData({
        totalFeedbackCount: 0,
        averageRating: 5.0,
        feedbackCountByCategory: {
          ITINERARY_PACING: 0,
          ACCESSIBILITY: 0,
          FOOD_DINING: 0,
          GROUNDING_ACCURACY: 0,
        },
        topReportedIssues: ['No reported issues yet. Be the first to submit traveller feedback!'],
        retrievalHitRate: 1.0,
        mockDataDisclosureRate: 0.0,
      });
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchInsights();
  }, []);

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-200 dark:border-slate-800 pb-5">
        <div>
          <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-terracotta-600 dark:text-terracotta-400">
            <ShieldCheck className="w-4 h-4 text-emerald-600" />
            Responsible AI & Quality Metrics
          </div>
          <h1 className="text-3xl font-extrabold text-slate-900 dark:text-white mt-1">
            System Insights & Evaluation
          </h1>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            Live telemetry monitoring RAG retrieval hit rates, mock-data disclosure compliance, and traveller feedback loops.
          </p>
        </div>

        <button
          onClick={fetchInsights}
          className="flex items-center gap-1.5 px-4 py-2 text-xs font-semibold rounded-xl bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 shadow-sm transition-all self-start sm:self-center"
        >
          <RotateCcw className={`w-3.5 h-3.5 ${isLoading ? 'animate-spin' : ''}`} />
          <span>Refresh Telemetry</span>
        </button>
      </div>

      {/* KPI Cards Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        {/* Total Feedback */}
        <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-5 shadow-sm space-y-2">
          <div className="flex items-center justify-between text-slate-500 dark:text-slate-400">
            <span className="text-xs font-bold uppercase tracking-wider">Total Feedback Logs</span>
            <MessageSquare className="w-4 h-4 text-terracotta-500" />
          </div>
          <div className="text-3xl font-black text-slate-900 dark:text-white">
            {data ? data.totalFeedbackCount : '...'}
          </div>
          <p className="text-xs text-slate-500 dark:text-slate-400">Evaluations recorded</p>
        </div>

        {/* Average Rating */}
        <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-5 shadow-sm space-y-2">
          <div className="flex items-center justify-between text-slate-500 dark:text-slate-400">
            <span className="text-xs font-bold uppercase tracking-wider">Traveller Satisfaction</span>
            <Star className="w-4 h-4 text-amber-500 fill-amber-500" />
          </div>
          <div className="text-3xl font-black text-slate-900 dark:text-white flex items-baseline gap-1.5">
            {data ? data.averageRating.toFixed(1) : '...'}
            <span className="text-sm font-semibold text-slate-400">/ 5.0</span>
          </div>
          <p className="text-xs text-slate-500 dark:text-slate-400">Based on submitted reviews</p>
        </div>

        {/* RAG Retrieval Hit-Rate */}
        <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-5 shadow-sm space-y-2">
          <div className="flex items-center justify-between text-slate-500 dark:text-slate-400">
            <span className="text-xs font-bold uppercase tracking-wider">RAG Retrieval Hit Rate</span>
            <Activity className="w-4 h-4 text-emerald-500" />
          </div>
          <div className="text-3xl font-black text-slate-900 dark:text-white">
            {data ? `${Math.round(data.retrievalHitRate * 100)}%` : '...'}
          </div>
          <p className="text-xs text-slate-500 dark:text-slate-400">Cosine similarity threshold pass rate</p>
        </div>

        {/* Mock Data Disclosure Rate */}
        <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-5 shadow-sm space-y-2">
          <div className="flex items-center justify-between text-slate-500 dark:text-slate-400">
            <span className="text-xs font-bold uppercase tracking-wider">Disclosure Accuracy</span>
            <CheckCircle2 className="w-4 h-4 text-terracotta-500" />
          </div>
          <div className="text-3xl font-black text-slate-900 dark:text-white">
            {data ? `${Math.round(data.mockDataDisclosureRate * 100)}%` : '...'}
          </div>
          <p className="text-xs text-slate-500 dark:text-slate-400">Responsible AI caveat disclosures</p>
        </div>
      </div>

      {/* Two Column Section: Category Distribution & Reported Issues */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Category Breakdown */}
        <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-6 shadow-sm space-y-4">
          <h3 className="font-bold text-lg text-slate-900 dark:text-white flex items-center gap-2">
            <BarChart3 className="w-5 h-5 text-terracotta-600" />
            Feedback Breakdown by Dimension
          </h3>
          <p className="text-xs text-slate-500 dark:text-slate-400">
            Monitors which areas of the travel experience receive the most traveller inputs.
          </p>

          <div className="space-y-3 pt-2">
            {data && data.feedbackCountByCategory && Object.entries(data.feedbackCountByCategory).length > 0 ? (
              Object.entries(data.feedbackCountByCategory).map(([cat, count]) => {
                const total = Math.max(data.totalFeedbackCount, 1);
                const pct = Math.round((Number(count) / total) * 100);
                return (
                  <div key={cat} className="space-y-1">
                    <div className="flex justify-between text-xs font-semibold text-slate-700 dark:text-slate-300">
                      <span>{cat.replace(/_/g, ' ')}</span>
                      <span>{count} logs ({pct}%)</span>
                    </div>
                    <div className="h-2 w-full bg-slate-100 dark:bg-slate-800 rounded-full overflow-hidden">
                      <div
                        className="h-full bg-terracotta-500 rounded-full transition-all duration-500"
                        style={{ width: `${Math.max(pct, 4)}%` }}
                      />
                    </div>
                  </div>
                );
              })
            ) : (
              <p className="text-xs text-slate-400 py-4 text-center">No categories recorded yet.</p>
            )}
          </div>
        </div>

        {/* Top Reported Issues */}
        <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-6 shadow-sm space-y-4">
          <h3 className="font-bold text-lg text-slate-900 dark:text-white flex items-center gap-2">
            <AlertTriangle className="w-5 h-5 text-amber-500" />
            Top Community Reported Observations
          </h3>
          <p className="text-xs text-slate-500 dark:text-slate-400">
            Identifies systemic constraints (such as midday summer heat, missing ramps, or peak crowds) to auto-tune future itineraries.
          </p>

          <div className="space-y-2.5 pt-2">
            {data && data.topReportedIssues && data.topReportedIssues.length > 0 ? (
              data.topReportedIssues.map((issue, idx) => (
                <div
                  key={idx}
                  className="flex items-start gap-3 p-3.5 rounded-xl bg-slate-50 dark:bg-slate-800/60 border border-slate-100 dark:border-slate-800 text-xs text-slate-700 dark:text-slate-300"
                >
                  <span className="w-5 h-5 rounded-full bg-terracotta-100 dark:bg-terracotta-950 text-terracotta-600 dark:text-terracotta-400 flex items-center justify-center font-bold text-[10px] shrink-0">
                    {idx + 1}
                  </span>
                  <span className="leading-relaxed">{issue}</span>
                </div>
              ))
            ) : (
              <p className="text-xs text-slate-400 py-4 text-center">No issues reported.</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
