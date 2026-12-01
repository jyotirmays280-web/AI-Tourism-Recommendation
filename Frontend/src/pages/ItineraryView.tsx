import React, { useState } from 'react';
import { NavLink } from 'react-router-dom';
import {
  CalendarDays,
  Clock,
  MapPin,
  Accessibility,
  Sparkles,
  Layers,
  Printer,
  Copy,
  SlidersHorizontal,
  MessageSquareHeart,
  AlertTriangle,
  Compass,
  ArrowRight,
  ChevronDown,
  ChevronUp,
  Loader2,
  Check,
} from 'lucide-react';
import { useItineraryStore } from '../store/useItineraryStore';
import { usePreferenceStore } from '../store/usePreferenceStore';
import { FeedbackModal } from '../components/FeedbackModal';
import toast from 'react-hot-toast';

export const ItineraryView: React.FC = () => {
  const { activePlan, selectedDay, selectDay, generateItinerary, isGenerating } = useItineraryStore();
  const { currentPreference } = usePreferenceStore();

  const [overrideModalOpen, setOverrideModalOpen] = useState(false);
  const [constraintOverride, setConstraintOverride] = useState('');
  const [feedbackOpen, setFeedbackOpen] = useState(false);
  const [expandedCitations, setExpandedCitations] = useState<Record<number, boolean>>({});
  const [copied, setCopied] = useState(false);

  const toggleCitation = (attractionId: number) => {
    setExpandedCitations((prev) => ({
      ...prev,
      [attractionId]: !prev[attractionId],
    }));
  };

  const handleApplyOverride = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!currentPreference?.tripPreferenceId) {
      toast.error('No active trip context found. Please set your preferences first.');
      return;
    }
    try {
      toast.loading('Regenerating itinerary with constraints...', { id: 'regen-toast' });
      await generateItinerary(currentPreference.tripPreferenceId, constraintOverride);
      setOverrideModalOpen(false);
      setConstraintOverride('');
      toast.success('Itinerary updated with your constraint!', { id: 'regen-toast' });
    } catch (err: any) {
      toast.error(err.message || 'Failed to modify itinerary', { id: 'regen-toast' });
    }
  };

  const handleCopyMarkdown = () => {
    if (!activePlan) return;
    let md = `# Travel Itinerary: ${activePlan.destination}\n\n`;
    activePlan.days.forEach((day) => {
      md += `## Day ${day.dayNumber} (Est. ${Math.round(day.estimatedTotalMinutes / 60)} hrs)\n\n`;
      day.items.forEach((item, idx) => {
        md += `${idx + 1}. **${item.name}** (${item.category}) - ${item.indicativeDurationMinutes} mins\n`;
        if (item.reasonForRecommendation) {
          md += `   - *Why recommended:* ${item.reasonForRecommendation}\n`;
        }
        if (item.accessibilityNotes) {
          md += `   - *Accessibility:* ${item.accessibilityNotes}\n`;
        }
        md += '\n';
      });
    });
    navigator.clipboard.writeText(md);
    setCopied(true);
    toast.success('Itinerary Markdown copied to clipboard!');
    setTimeout(() => setCopied(false), 2000);
  };

  const handlePrint = () => {
    window.print();
  };

  if (isGenerating) {
    return (
      <div className="max-w-5xl mx-auto px-4 sm:px-6 py-12 space-y-6">
        <div className="h-8 w-64 bg-slate-200 dark:bg-slate-800 rounded-lg animate-pulse" />
        <div className="flex gap-2">
          {[1, 2, 3].map((i) => (
            <div key={i} className="h-10 w-24 bg-slate-200 dark:bg-slate-800 rounded-xl animate-pulse" />
          ))}
        </div>
        <div className="space-y-4 pt-4">
          {[1, 2, 3].map((i) => (
            <div key={i} className="p-6 bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl shadow-sm space-y-3">
              <div className="h-5 w-48 bg-slate-200 dark:bg-slate-800 rounded animate-pulse" />
              <div className="h-4 w-32 bg-slate-100 dark:bg-slate-800 rounded animate-pulse" />
              <div className="h-16 w-full bg-slate-50 dark:bg-slate-800/60 rounded animate-pulse" />
            </div>
          ))}
        </div>
      </div>
    );
  }

  if (!activePlan || !activePlan.days || activePlan.days.length === 0) {
    return (
      <div className="max-w-2xl mx-auto px-4 py-20 text-center space-y-5">
        <div className="w-16 h-16 rounded-2xl bg-terracotta-100 dark:bg-terracotta-950/70 text-terracotta-600 dark:text-terracotta-400 mx-auto flex items-center justify-center shadow-inner">
          <Compass className="w-8 h-8" />
        </div>
        <div className="space-y-2">
          <h2 className="text-2xl font-bold text-slate-900 dark:text-white">No Active Itinerary Yet</h2>
          <p className="text-sm text-slate-500 dark:text-slate-400 max-w-md mx-auto">
            Ready to explore? Configure your travel duration, destination, party, and interests to generate a day-wise plan.
          </p>
        </div>
        <NavLink
          to="/"
          className="inline-flex items-center gap-2 px-6 py-3 rounded-xl font-bold text-white bg-terracotta-600 hover:bg-terracotta-700 shadow-md shadow-terracotta-600/20 transition-all hover:scale-105"
        >
          <span>Start Trip Planner</span>
          <ArrowRight className="w-4 h-4" />
        </NavLink>
      </div>
    );
  }

  const currentDayPlan = activePlan.days.find((d) => d.dayNumber === selectedDay) || activePlan.days[0];

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6 print-page">
      {/* Top Header & Destination Context */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 border-b border-slate-200 dark:border-slate-800 pb-5">
        <div>
          <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-terracotta-600 dark:text-terracotta-400">
            <MapPin className="w-4 h-4" />
            Personalized Travel Blueprint
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-900 dark:text-white mt-1">
            {activePlan.destination} Itinerary
          </h1>
          <p className="text-xs sm:text-sm text-slate-500 dark:text-slate-400">
            {activePlan.days.length}-day smart schedule curated by Gemini AI &amp; PGVector similarity
          </p>
        </div>

        {/* Action Buttons */}
        <div className="flex flex-wrap items-center gap-2 no-print">
          <button
            onClick={() => setOverrideModalOpen(true)}
            className="flex items-center gap-1.5 px-3.5 py-2 text-xs font-semibold rounded-xl bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-700 hover:border-terracotta-500 text-slate-700 dark:text-slate-200 shadow-sm transition-all"
            title="Modify with constraint (e.g. afternoon rest)"
          >
            <SlidersHorizontal className="w-3.5 h-3.5 text-terracotta-500" />
            <span>Tune Constraints</span>
          </button>

          <button
            onClick={handleCopyMarkdown}
            className="flex items-center gap-1.5 px-3 py-2 text-xs font-semibold rounded-xl bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 shadow-sm transition-all"
            title="Copy as Markdown"
          >
            {copied ? <Check className="w-3.5 h-3.5 text-emerald-500" /> : <Copy className="w-3.5 h-3.5 text-slate-400" />}
            <span className="hidden sm:inline">{copied ? 'Copied' : 'Copy'}</span>
          </button>

          <button
            onClick={handlePrint}
            className="flex items-center gap-1.5 px-3 py-2 text-xs font-semibold rounded-xl bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 shadow-sm transition-all"
            title="Print Itinerary"
          >
            <Printer className="w-3.5 h-3.5 text-slate-400" />
            <span className="hidden sm:inline">Print</span>
          </button>

          <button
            onClick={() => setFeedbackOpen(true)}
            className="flex items-center gap-1.5 px-3.5 py-2 text-xs font-semibold rounded-xl bg-terracotta-600 hover:bg-terracotta-700 text-white shadow-sm transition-all"
          >
            <MessageSquareHeart className="w-3.5 h-3.5" />
            <span>Rate Plan</span>
          </button>
        </div>
      </div>

      {/* Mock Data Banner if containsMockData is true */}
      {activePlan.containsMockData && (
        <div className="flex items-center gap-2.5 p-3 rounded-xl bg-amber-50 dark:bg-amber-950/40 border border-amber-200 dark:border-amber-800 text-amber-900 dark:text-amber-200 text-xs">
          <AlertTriangle className="w-4 h-4 text-amber-600 shrink-0" />
          <span>
            <strong>Responsible AI Disclosure:</strong> Some items in this itinerary use prototype sample datasets to illustrate pacing.
          </span>
        </div>
      )}

      {/* Day Selector Tabs */}
      <div className="flex items-center justify-between overflow-x-auto pb-2 no-print">
        <div className="flex items-center gap-2">
          {activePlan.days.map((day) => {
            const isSelected = day.dayNumber === selectedDay;
            return (
              <button
                key={day.dayNumber}
                onClick={() => selectDay(day.dayNumber)}
                className={`flex items-center gap-2 px-4 py-2.5 rounded-xl text-sm font-semibold transition-all whitespace-nowrap ${
                  isSelected
                    ? 'bg-terracotta-600 text-white shadow-md shadow-terracotta-600/25'
                    : 'bg-white dark:bg-slate-800 text-slate-700 dark:text-slate-300 border border-slate-200 dark:border-slate-700 hover:border-slate-400'
                }`}
              >
                <CalendarDays className="w-4 h-4" />
                <span>Day {day.dayNumber}</span>
                <span className={`text-[10px] px-1.5 py-0.5 rounded-full ${isSelected ? 'bg-terracotta-700 text-terracotta-100' : 'bg-slate-100 dark:bg-slate-700 text-slate-500 dark:text-slate-300'}`}>
                  {Math.round(day.estimatedTotalMinutes / 60)}h
                </span>
              </button>
            );
          })}
        </div>
      </div>

      {/* Day Details Bar */}
      <div className="flex items-center justify-between p-4 rounded-xl bg-slate-100/70 dark:bg-slate-800/60 text-xs text-slate-600 dark:text-slate-300">
        <div className="flex items-center gap-2 font-medium">
          <Clock className="w-4 h-4 text-terracotta-600" />
          <span>Total Estimated Exploration Time: <strong>{Math.round(currentDayPlan.estimatedTotalMinutes / 60)} hours ({currentDayPlan.estimatedTotalMinutes} mins)</strong></span>
        </div>
        <div>
          <span>{currentDayPlan.items.length} Curated Stops</span>
        </div>
      </div>

      {/* Timeline Items */}
      <div className="space-y-4 relative before:absolute before:inset-0 before:left-5 before:w-0.5 before:bg-slate-200 dark:before:bg-slate-800">
        {currentDayPlan.items.map((item, idx) => {
          const isCitedOpen = expandedCitations[item.attractionId];
          return (
            <div key={item.attractionId} className="relative pl-12 group">
              {/* Timeline circle badge */}
              <div className="absolute left-2.5 top-5 -translate-x-1/2 w-6 h-6 rounded-full bg-white dark:bg-slate-900 border-2 border-terracotta-500 text-terracotta-600 dark:text-terracotta-400 text-xs font-bold flex items-center justify-center shadow-sm">
                {idx + 1}
              </div>

              {/* Card Container */}
              <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-5 sm:p-6 shadow-sm hover:shadow-md transition-shadow space-y-4">
                <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-2">
                  <div>
                    <div className="flex flex-wrap items-center gap-2">
                      <h3 className="text-lg font-bold text-slate-900 dark:text-white">
                        {item.name}
                      </h3>
                      <span className="text-xs px-2.5 py-0.5 rounded-full bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 font-medium">
                        {item.category}
                      </span>
                      {item.isMock && (
                        <span className="text-[10px] px-2 py-0.5 rounded-full bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300 font-medium">
                          Prototype Seed
                        </span>
                      )}
                    </div>
                  </div>

                  <div className="flex items-center gap-1.5 text-xs font-semibold px-2.5 py-1 rounded-lg bg-terracotta-50 dark:bg-terracotta-950/60 text-terracotta-700 dark:text-terracotta-300 shrink-0 self-start">
                    <Clock className="w-3.5 h-3.5" />
                    <span>{item.indicativeDurationMinutes} mins</span>
                  </div>
                </div>

                {/* AI Rationale / Explanation */}
                {item.reasonForRecommendation && (
                  <div className="p-3.5 rounded-xl bg-terracotta-50/50 dark:bg-slate-800/50 border border-terracotta-100 dark:border-slate-700/60 text-xs sm:text-sm text-slate-700 dark:text-slate-300 space-y-1">
                    <div className="flex items-center gap-1.5 font-semibold text-terracotta-800 dark:text-terracotta-300 text-xs">
                      <Sparkles className="w-3.5 h-3.5 text-terracotta-600 dark:text-terracotta-400" />
                      Why recommended for your itinerary:
                    </div>
                    <p className="leading-relaxed">{item.reasonForRecommendation}</p>
                  </div>
                )}

                {/* Accessibility Notes */}
                {item.accessibilityNotes && (
                  <div className="flex items-start gap-2 text-xs text-slate-600 dark:text-slate-400">
                    <Accessibility className="w-4 h-4 text-emerald-600 shrink-0 mt-0.5" />
                    <span>
                      <strong className="text-slate-700 dark:text-slate-300">Accessibility:</strong> {item.accessibilityNotes}
                    </span>
                  </div>
                )}

                {/* Citations Toggle */}
                {item.sourceIds && item.sourceIds.length > 0 && (
                  <div className="pt-1 border-t border-slate-100 dark:border-slate-800">
                    <button
                      onClick={() => toggleCitation(item.attractionId)}
                      className="flex items-center gap-1 text-[11px] font-semibold text-slate-500 hover:text-terracotta-600 dark:hover:text-terracotta-400 transition-colors"
                    >
                      <Layers className="w-3.5 h-3.5" />
                      <span>{isCitedOpen ? 'Hide Evidence Sources' : `Show Grounded Sources (${item.sourceIds.length})`}</span>
                      {isCitedOpen ? <ChevronUp className="w-3 h-3" /> : <ChevronDown className="w-3 h-3" />}
                    </button>

                    {isCitedOpen && (
                      <div className="mt-2 flex flex-wrap gap-1.5">
                        {item.sourceIds.map((srcId) => (
                          <span
                            key={srcId}
                            className="px-2 py-0.5 rounded-md bg-slate-100 dark:bg-slate-800 text-[10px] font-mono text-slate-600 dark:text-slate-400 border border-slate-200 dark:border-slate-700"
                          >
                            {srcId}
                          </span>
                        ))}
                      </div>
                    )}
                  </div>
                )}
              </div>
            </div>
          );
        })}
      </div>

      {/* Constraint Override Tuning Modal */}
      {overrideModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/70 backdrop-blur-sm animate-in fade-in">
          <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl max-w-md w-full p-6 shadow-2xl space-y-4">
            <h3 className="font-bold text-lg text-slate-900 dark:text-white">
              Tune Itinerary Constraints
            </h3>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Supply a customized condition to re-rank the schedule (e.g. <em>"Avoid outdoor afternoon heat"</em> or <em>"Prioritize royal architecture on Day 1"</em>).
            </p>
            <form onSubmit={handleApplyOverride} className="space-y-4">
              <textarea
                value={constraintOverride}
                onChange={(e) => setConstraintOverride(e.target.value)}
                rows={3}
                placeholder="Type your constraint override..."
                className="w-full px-3.5 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-white text-sm focus:ring-2 focus:ring-terracotta-500 focus:outline-none"
                required
              />
              <div className="flex justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setOverrideModalOpen(false)}
                  className="px-4 py-2 text-sm text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 rounded-lg"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 text-sm font-semibold rounded-lg bg-terracotta-600 hover:bg-terracotta-700 text-white"
                >
                  Re-generate Itinerary
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Feedback Modal */}
      <FeedbackModal
        isOpen={feedbackOpen}
        onClose={() => setFeedbackOpen(false)}
        tripPreferenceId={currentPreference?.tripPreferenceId || 1}
        destinationName={activePlan.destination}
      />
    </div>
  );
};
