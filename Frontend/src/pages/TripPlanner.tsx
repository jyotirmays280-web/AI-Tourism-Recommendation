import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Compass,
  MapPin,
  Calendar,
  Users,
  Wallet,
  Sparkles,
  Accessibility,
  Languages,
  ArrowRight,
  Check,
  Loader2,
  Clock,
  HeartHandshake,
} from 'lucide-react';
import { tourismApi } from '../services/tourismApi';
import { usePreferenceStore } from '../store/usePreferenceStore';
import { useItineraryStore } from '../store/useItineraryStore';
import toast from 'react-hot-toast';

const POPULAR_DESTINATIONS = [
  { name: 'Jaipur', state: 'Rajasthan', tag: 'Royal Palaces & Forts' },
  { name: 'Udaipur', state: 'Rajasthan', tag: 'Lakes & Romance' },
  { name: 'Delhi', state: 'NCR', tag: 'Monuments & Street Food' },
  { name: 'Varanasi', state: 'Uttar Pradesh', tag: 'Ghats & Spirituality' },
  { name: 'Agra', state: 'Uttar Pradesh', tag: 'Taj Mahal & Heritage' },
  { name: 'Goa', state: 'Goa', tag: 'Coastal & Portuguese Architecture' },
];

const INTEREST_OPTIONS = [
  { id: 'heritage', label: 'Historical Heritage', icon: '🏰' },
  { id: 'culture', label: 'Local Culture & Traditions', icon: '🎭' },
  { id: 'food', label: 'Culinary & Street Food', icon: '🍲' },
  { id: 'photography', label: 'Scenic & Photography', icon: '📸' },
  { id: 'nature', label: 'Nature & Parks', icon: '🌿' },
  { id: 'architecture', label: 'Ancient Architecture', icon: '🏛️' },
  { id: 'shopping', label: 'Bazaars & Handicrafts', icon: '🛍️' },
  { id: 'spiritual', label: 'Spiritual & Temples', icon: '🪔' },
];

const TRAVELLER_TYPES = [
  { id: 'solo', label: 'Solo Explorer', desc: 'Flexible pacing, personal discovery' },
  { id: 'couple', label: 'Couple / Romantic', desc: 'Curated vistas, relaxed dining' },
  { id: 'family', label: 'Family with Kids', desc: 'Comfortable transit, family-friendly stops' },
  { id: 'friends', label: 'Group of Friends', desc: 'High energy, diverse attractions' },
];

const BUDGET_BANDS = [
  { id: 'budget', label: 'Budget Friendly', desc: 'Heritage walks, transit savings, street gems' },
  { id: 'moderate', label: 'Comfort / Moderate', desc: 'Balanced mid-range entry passes & dining' },
  { id: 'luxury', label: 'Luxury & Curated', desc: 'Premium private guides & royal experiences' },
];

const MOBILITY_OPTIONS = [
  { id: 'wheelchair', label: 'Wheelchair / Ramp Accessible' },
  { id: 'elderly-friendly', label: 'Elderly-Friendly (Minimal stairs)' },
  { id: 'walking-friendly', label: 'Walking Moderate' },
  { id: 'vehicle-accessible', label: 'Drop-off near entrance' },
];

export const TripPlanner: React.FC = () => {
  const navigate = useNavigate();
  const { setPreference, currentPreference } = usePreferenceStore();
  const { generateItinerary, isGenerating } = useItineraryStore();

  const [destination, setDestination] = useState<string>(currentPreference?.destination || 'Jaipur');
  const [dayCount, setDayCount] = useState<number>(currentPreference?.dayCount || 3);
  const [interests, setInterests] = useState<string[]>(
    currentPreference?.interests && currentPreference.interests.length > 0
      ? currentPreference.interests
      : ['heritage', 'culture', 'food']
  );
  const [travellerType, setTravellerType] = useState<string>(currentPreference?.travellerType || 'couple');
  const [budgetBand, setBudgetBand] = useState<string>(currentPreference?.budgetBand || 'moderate');
  const [mobilityNeeds, setMobilityNeeds] = useState<string[]>(
    currentPreference?.mobilityNeeds || ['walking-friendly']
  );
  const [languagePreference, setLanguagePreference] = useState<string>(
    currentPreference?.languagePreference || 'en'
  );
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);

  const toggleInterest = (id: string) => {
    setInterests((prev) =>
      prev.includes(id) ? prev.filter((i) => i !== id) : [...prev, id]
    );
  };

  const toggleMobility = (id: string) => {
    setMobilityNeeds((prev) =>
      prev.includes(id) ? prev.filter((m) => m !== id) : [...prev, id]
    );
  };

  const handlePlanAndGenerate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!destination.trim()) {
      toast.error('Please choose or enter a destination.');
      return;
    }
    if (interests.length === 0) {
      toast.error('Select at least one travel interest.');
      return;
    }

    setIsSubmitting(true);
    try {
      const tripReq = {
        destination: destination.trim(),
        dayCount: Number(dayCount),
        interests,
        budgetBand,
        travellerType,
        mobilityNeeds,
        languagePreference,
      };

      toast.loading('Saving traveller preferences...', { id: 'plan-toast' });
      const savedContext = await tourismApi.captureTripPreference(tripReq);
      setPreference(savedContext);

      toast.loading('Synthesizing day-by-day itinerary with Gemini & PGVector...', { id: 'plan-toast' });
      await generateItinerary(savedContext.tripPreferenceId);

      toast.success('Your personalized itinerary is ready!', { id: 'plan-toast' });
      navigate('/itinerary');
    } catch (err: any) {
      toast.error(err.message || 'Error occurred while creating itinerary', { id: 'plan-toast' });
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Hero Header */}
      <div className="text-center max-w-3xl mx-auto space-y-3">
        <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-terracotta-100 dark:bg-terracotta-950/80 text-terracotta-800 dark:text-terracotta-300 text-xs font-semibold tracking-wide border border-terracotta-200 dark:border-terracotta-800">
          <Sparkles className="w-3.5 h-3.5 text-terracotta-600 dark:text-terracotta-400" />
          RAG-Powered Personalized Travel Planner
        </div>
        <h1 className="text-3xl sm:text-4xl font-extrabold tracking-tight text-slate-900 dark:text-white">
          Design Your Ideal Journey in India
        </h1>
        <p className="text-sm sm:text-base text-slate-600 dark:text-slate-300">
          Tell WanderAI your travel preferences, party style, and mobility needs. Our grounding engine ranks attractions, balances travel pacing, and prepares an interactive day-by-day plan.
        </p>
      </div>

      <form onSubmit={handlePlanAndGenerate} className="space-y-8">
        {/* Step 1: Destination & Duration */}
        <section className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-6 sm:p-8 shadow-sm space-y-6">
          <div className="flex items-center gap-3 border-b border-slate-100 dark:border-slate-800 pb-4">
            <div className="w-8 h-8 rounded-lg bg-terracotta-500 text-white flex items-center justify-center font-bold text-sm shadow-sm">
              1
            </div>
            <div>
              <h2 className="text-lg font-bold text-slate-900 dark:text-white">Destination & Duration</h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">Choose a primed destination or type your target city</p>
            </div>
          </div>

          <div className="space-y-4">
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-700 dark:text-slate-300 mb-2">
                Destination City
              </label>
              <div className="relative">
                <MapPin className="w-5 h-5 absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400" />
                <input
                  type="text"
                  value={destination}
                  onChange={(e) => setDestination(e.target.value)}
                  placeholder="e.g. Jaipur, Udaipur, Delhi..."
                  className="w-full pl-11 pr-4 py-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50/70 dark:bg-slate-800 text-slate-900 dark:text-white font-medium focus:ring-2 focus:ring-terracotta-500 focus:outline-none transition-all"
                  required
                />
              </div>

              {/* Popular quick picks */}
              <div className="flex flex-wrap gap-2 pt-3">
                <span className="text-xs text-slate-500 dark:text-slate-400 self-center mr-1">Suggested:</span>
                {POPULAR_DESTINATIONS.map((d) => (
                  <button
                    key={d.name}
                    type="button"
                    onClick={() => setDestination(d.name)}
                    className={`px-3 py-1.5 rounded-lg text-xs font-medium border transition-all ${
                      destination.toLowerCase() === d.name.toLowerCase()
                        ? 'bg-terracotta-600 text-white border-terracotta-600 shadow-sm'
                        : 'bg-white dark:bg-slate-800 text-slate-700 dark:text-slate-300 border-slate-200 dark:border-slate-700 hover:border-terracotta-400'
                    }`}
                  >
                    {d.name}
                    <span className="text-[10px] opacity-75 ml-1">({d.state})</span>
                  </button>
                ))}
              </div>
            </div>

            {/* Day Count Stepper */}
            <div className="pt-2">
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-700 dark:text-slate-300 mb-2">
                Number of Days ({dayCount} {dayCount === 1 ? 'day' : 'days'})
              </label>
              <div className="flex items-center gap-3">
                {[1, 2, 3, 4, 5, 7].map((num) => (
                  <button
                    key={num}
                    type="button"
                    onClick={() => setDayCount(num)}
                    className={`flex-1 py-2.5 rounded-xl text-sm font-semibold border transition-all ${
                      dayCount === num
                        ? 'bg-terracotta-50 text-terracotta-700 border-terracotta-500 dark:bg-terracotta-950 dark:text-terracotta-300 shadow-sm'
                        : 'bg-white dark:bg-slate-800 text-slate-700 dark:text-slate-300 border-slate-200 dark:border-slate-700 hover:border-slate-400'
                    }`}
                  >
                    {num} {num === 1 ? 'Day' : 'Days'}
                  </button>
                ))}
              </div>
            </div>
          </div>
        </section>

        {/* Step 2: Party & Budget */}
        <section className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-6 sm:p-8 shadow-sm space-y-6">
          <div className="flex items-center gap-3 border-b border-slate-100 dark:border-slate-800 pb-4">
            <div className="w-8 h-8 rounded-lg bg-terracotta-500 text-white flex items-center justify-center font-bold text-sm shadow-sm">
              2
            </div>
            <div>
              <h2 className="text-lg font-bold text-slate-900 dark:text-white">Travel Party & Budget</h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">Tailors distance clustering and attraction intensity</p>
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {/* Traveller Type */}
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-700 dark:text-slate-300 mb-3">
                Who Is Travelling?
              </label>
              <div className="space-y-2">
                {TRAVELLER_TYPES.map((t) => (
                  <label
                    key={t.id}
                    onClick={() => setTravellerType(t.id)}
                    className={`flex items-start gap-3 p-3 rounded-xl border cursor-pointer transition-all ${
                      travellerType === t.id
                        ? 'border-terracotta-500 bg-terracotta-50/60 dark:bg-terracotta-950/40 shadow-sm'
                        : 'border-slate-200 dark:border-slate-700 hover:border-slate-300 dark:hover:border-slate-600'
                    }`}
                  >
                    <input
                      type="radio"
                      name="travellerType"
                      checked={travellerType === t.id}
                      onChange={() => setTravellerType(t.id)}
                      className="mt-1 text-terracotta-600 focus:ring-terracotta-500"
                    />
                    <div>
                      <span className="block font-semibold text-sm text-slate-900 dark:text-white">{t.label}</span>
                      <span className="block text-xs text-slate-500 dark:text-slate-400">{t.desc}</span>
                    </div>
                  </label>
                ))}
              </div>
            </div>

            {/* Budget Band */}
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-700 dark:text-slate-300 mb-3">
                Budget Orientation
              </label>
              <div className="space-y-2">
                {BUDGET_BANDS.map((b) => (
                  <label
                    key={b.id}
                    onClick={() => setBudgetBand(b.id)}
                    className={`flex items-start gap-3 p-3 rounded-xl border cursor-pointer transition-all ${
                      budgetBand === b.id
                        ? 'border-terracotta-500 bg-terracotta-50/60 dark:bg-terracotta-950/40 shadow-sm'
                        : 'border-slate-200 dark:border-slate-700 hover:border-slate-300 dark:hover:border-slate-600'
                    }`}
                  >
                    <input
                      type="radio"
                      name="budgetBand"
                      checked={budgetBand === b.id}
                      onChange={() => setBudgetBand(b.id)}
                      className="mt-1 text-terracotta-600 focus:ring-terracotta-500"
                    />
                    <div>
                      <span className="block font-semibold text-sm text-slate-900 dark:text-white">{b.label}</span>
                      <span className="block text-xs text-slate-500 dark:text-slate-400">{b.desc}</span>
                    </div>
                  </label>
                ))}
              </div>
            </div>
          </div>
        </section>

        {/* Step 3: Interests & Accessibility */}
        <section className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-6 sm:p-8 shadow-sm space-y-6">
          <div className="flex items-center gap-3 border-b border-slate-100 dark:border-slate-800 pb-4">
            <div className="w-8 h-8 rounded-lg bg-terracotta-500 text-white flex items-center justify-center font-bold text-sm shadow-sm">
              3
            </div>
            <div>
              <h2 className="text-lg font-bold text-slate-900 dark:text-white">Interests & Mobility Needs</h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">Drives PGVector similarity rankings and accessibility filtering</p>
            </div>
          </div>

          {/* Interests Chips */}
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-700 dark:text-slate-300 mb-2">
              Select Your Top Interests (Select all that apply)
            </label>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5">
              {INTEREST_OPTIONS.map((item) => {
                const isSelected = interests.includes(item.id);
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => toggleInterest(item.id)}
                    className={`flex items-center gap-2 px-3 py-2.5 rounded-xl border text-xs sm:text-sm font-medium transition-all text-left ${
                      isSelected
                        ? 'bg-terracotta-50 border-terracotta-500 text-terracotta-900 dark:bg-terracotta-950 dark:text-terracotta-200 shadow-sm'
                        : 'bg-slate-50/50 dark:bg-slate-800/60 border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-300 hover:border-slate-300'
                    }`}
                  >
                    <span>{item.icon}</span>
                    <span className="truncate">{item.label}</span>
                    {isSelected && <Check className="w-3.5 h-3.5 ml-auto text-terracotta-600 dark:text-terracotta-400" />}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Mobility Needs */}
          <div className="pt-2">
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-700 dark:text-slate-300 mb-2 flex items-center gap-1.5">
              <Accessibility className="w-4 h-4 text-emerald-600 dark:text-emerald-400" />
              Mobility & Accessibility Considerations
            </label>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
              {MOBILITY_OPTIONS.map((m) => {
                const isChecked = mobilityNeeds.includes(m.id);
                return (
                  <button
                    key={m.id}
                    type="button"
                    onClick={() => toggleMobility(m.id)}
                    className={`flex items-center justify-between p-3 rounded-xl border text-xs font-medium transition-all ${
                      isChecked
                        ? 'bg-emerald-50 border-emerald-500 text-emerald-900 dark:bg-emerald-950/40 dark:text-emerald-200 shadow-sm'
                        : 'bg-white dark:bg-slate-800 border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-300'
                    }`}
                  >
                    <span>{m.label}</span>
                    <div
                      className={`w-4 h-4 rounded border flex items-center justify-center ${
                        isChecked
                          ? 'bg-emerald-600 border-emerald-600 text-white'
                          : 'border-slate-300 dark:border-slate-600'
                      }`}
                    >
                      {isChecked && <Check className="w-3 h-3" />}
                    </div>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Language preference */}
          <div className="pt-2">
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-700 dark:text-slate-300 mb-2 flex items-center gap-1.5">
              <Languages className="w-4 h-4 text-amber-600" />
              Language Preference for Explanation & Audio
            </label>
            <div className="flex gap-3">
              {[
                { code: 'en', label: 'English' },
                { code: 'hi', label: 'Hindi (हिंदी)' },
                { code: 'hinglish', label: 'Hinglish (Colloquial)' },
              ].map((lang) => (
                <button
                  key={lang.code}
                  type="button"
                  onClick={() => setLanguagePreference(lang.code)}
                  className={`px-4 py-2 rounded-xl text-xs sm:text-sm font-semibold border transition-all ${
                    languagePreference === lang.code
                      ? 'bg-amber-50 border-amber-500 text-amber-900 dark:bg-amber-950/40 dark:text-amber-200 shadow-sm'
                      : 'bg-white dark:bg-slate-800 border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-300'
                  }`}
                >
                  {lang.label}
                </button>
              ))}
            </div>
          </div>
        </section>

        {/* Submit Action Bar */}
        <div className="flex items-center justify-between pt-4">
          <p className="text-xs text-slate-500 dark:text-slate-400">
            * Submitting triggers preferences capture & instant day-wise itinerary synthesis.
          </p>
          <button
            type="submit"
            disabled={isSubmitting || isGenerating}
            className="flex items-center gap-2 px-8 py-3.5 rounded-xl font-bold text-white bg-gradient-to-r from-terracotta-600 via-amber-600 to-terracotta-700 hover:from-terracotta-700 hover:to-amber-700 shadow-lg shadow-terracotta-600/25 hover:shadow-terracotta-600/35 hover:-translate-y-0.5 transition-all disabled:opacity-60 disabled:hover:translate-y-0"
          >
            {isSubmitting || isGenerating ? (
              <>
                <Loader2 className="w-5 h-5 animate-spin" />
                <span>Synthesizing Itinerary...</span>
              </>
            ) : (
              <>
                <span>Generate Smart Itinerary</span>
                <ArrowRight className="w-5 h-5" />
              </>
            )}
          </button>
        </div>
      </form>
    </div>
  );
};
