import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  MapPin,
  Search,
  Filter,
  Accessibility,
  Clock,
  Sparkles,
  MessageSquare,
  AlertCircle,
  Loader2,
} from 'lucide-react';
import { tourismApi } from '../services/tourismApi';
import type { RecommendationResponse } from '../types/tourism';
import toast from 'react-hot-toast';

const CATEGORIES = ['All', 'Historical Monument', 'Fort', 'Palace', 'Museum', 'Religious Site', 'Bazaar'];

export const AttractionsCatalog: React.FC = () => {
  const navigate = useNavigate();
  const [destination, setDestination] = useState<string>('Jaipur');
  const [category, setCategory] = useState<string>('All');
  const [accessibleOnly, setAccessibleOnly] = useState<boolean>(false);
  const [attractions, setAttractions] = useState<RecommendationResponse[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(false);

  const fetchAttractions = async () => {
    if (!destination.trim()) return;
    setIsLoading(true);
    try {
      const data = await tourismApi.getAttractions(
        destination.trim(),
        category === 'All' ? undefined : category,
        undefined,
        accessibleOnly ? true : undefined
      );
      setAttractions(data);
    } catch (err: any) {
      toast.error(err.message || 'Failed to fetch attractions');
      setAttractions([]);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchAttractions();
  }, [category, accessibleOnly]);

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    fetchAttractions();
  };

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Page Header */}
      <div className="space-y-2">
        <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-terracotta-600 dark:text-terracotta-400">
          <MapPin className="w-4 h-4" />
          Prepared Tourism Knowledge Base
        </div>
        <h1 className="text-3xl font-extrabold text-slate-900 dark:text-white">
          Explore Attractions in {destination || 'India'}
        </h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Browse vetted attractions with duration benchmarks, accessibility audits, and grounded citations.
        </p>
      </div>

      {/* Filter and Search Bar */}
      <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-4 sm:p-5 shadow-sm space-y-4">
        <form onSubmit={handleSearchSubmit} className="flex flex-col sm:flex-row gap-3">
          <div className="relative flex-1">
            <Search className="w-4 h-4 absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400" />
            <input
              type="text"
              value={destination}
              onChange={(e) => setDestination(e.target.value)}
              placeholder="Search destination (e.g. Jaipur, Udaipur)..."
              className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-white text-sm focus:ring-2 focus:ring-terracotta-500 focus:outline-none"
            />
          </div>
          <button
            type="submit"
            className="px-5 py-2.5 rounded-xl font-semibold text-sm text-white bg-terracotta-600 hover:bg-terracotta-700 shadow-sm transition-colors"
          >
            Find Places
          </button>
        </form>

        {/* Filter Chips & Accessibility Toggle */}
        <div className="flex flex-wrap items-center justify-between gap-3 pt-2 border-t border-slate-100 dark:border-slate-800">
          <div className="flex flex-wrap items-center gap-1.5">
            <span className="text-xs text-slate-400 font-medium mr-1 flex items-center gap-1">
              <Filter className="w-3.5 h-3.5" /> Category:
            </span>
            {CATEGORIES.map((cat) => (
              <button
                key={cat}
                type="button"
                onClick={() => setCategory(cat)}
                className={`px-3 py-1 rounded-lg text-xs font-semibold transition-all ${
                  category === cat
                    ? 'bg-terracotta-600 text-white shadow-sm'
                    : 'bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 hover:bg-slate-200 dark:hover:bg-slate-700'
                }`}
              >
                {cat}
              </button>
            ))}
          </div>

          <label className="flex items-center gap-2 cursor-pointer text-xs font-semibold text-slate-700 dark:text-slate-300 select-none">
            <input
              type="checkbox"
              checked={accessibleOnly}
              onChange={(e) => setAccessibleOnly(e.target.checked)}
              className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 border-slate-300 dark:border-slate-600"
            />
            <Accessibility className="w-3.5 h-3.5 text-emerald-600" />
            <span>Accessible Only</span>
          </label>
        </div>
      </div>

      {/* Grid of Attraction Cards */}
      {isLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {[1, 2, 3, 4, 5, 6].map((i) => (
            <div key={i} className="p-6 rounded-2xl bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 space-y-3 animate-pulse">
              <div className="h-6 w-3/4 bg-slate-200 dark:bg-slate-800 rounded" />
              <div className="h-4 w-1/2 bg-slate-100 dark:bg-slate-800 rounded" />
              <div className="h-14 w-full bg-slate-50 dark:bg-slate-800/60 rounded" />
            </div>
          ))}
        </div>
      ) : attractions.length === 0 ? (
        <div className="p-12 text-center bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl space-y-3">
          <AlertCircle className="w-8 h-8 text-slate-400 mx-auto" />
          <h3 className="font-bold text-slate-900 dark:text-white">No Attractions Found</h3>
          <p className="text-xs text-slate-500 dark:text-slate-400 max-w-sm mx-auto">
            Try searching for another destination like <span className="font-semibold text-terracotta-600">Jaipur</span>, or reset your category filter.
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {attractions.map((place) => (
            <div
              key={place.attractionId}
              className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-6 shadow-sm hover:shadow-md transition-all flex flex-col justify-between space-y-4 group"
            >
              <div className="space-y-3">
                <div className="flex items-start justify-between gap-2">
                  <h3 className="font-bold text-lg text-slate-900 dark:text-white group-hover:text-terracotta-600 dark:group-hover:text-terracotta-400 transition-colors">
                    {place.name}
                  </h3>
                  <span className="text-xs font-semibold px-2 py-0.5 rounded-full bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 shrink-0">
                    {place.category}
                  </span>
                </div>

                <div className="flex items-center gap-3 text-xs text-slate-500 dark:text-slate-400">
                  <span className="flex items-center gap-1 font-medium">
                    <Clock className="w-3.5 h-3.5 text-terracotta-500" />
                    {place.indicativeDurationMinutes} mins visit
                  </span>
                  {place.isMock && (
                    <span className="text-[10px] px-1.5 py-0.5 rounded bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300">
                      Sample Data
                    </span>
                  )}
                </div>

                {place.accessibilityNotes && (
                  <div className="flex items-start gap-1.5 p-2.5 rounded-xl bg-slate-50 dark:bg-slate-800/50 text-xs text-slate-600 dark:text-slate-400 border border-slate-100 dark:border-slate-800">
                    <Accessibility className="w-3.5 h-3.5 text-emerald-600 shrink-0 mt-0.5" />
                    <span className="line-clamp-2">{place.accessibilityNotes}</span>
                  </div>
                )}
              </div>

              {/* Card Footer Action */}
              <div className="pt-2 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between">
                <span className="text-[11px] text-slate-400">
                  {place.sourceIds?.length || 0} Grounded Reference(s)
                </span>
                <button
                  onClick={() => navigate('/chat')}
                  className="flex items-center gap-1 text-xs font-semibold text-terracotta-600 dark:text-terracotta-400 hover:underline"
                >
                  <MessageSquare className="w-3.5 h-3.5" />
                  Ask AI About This
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
