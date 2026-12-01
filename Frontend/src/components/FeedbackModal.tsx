import React, { useState } from 'react';
import { Star, X, MessageSquareHeart, CheckCircle2, Loader2 } from 'lucide-react';
import { tourismApi } from '../services/tourismApi';
import toast from 'react-hot-toast';

interface FeedbackModalProps {
  isOpen: boolean;
  onClose: () => void;
  tripPreferenceId: number;
  destinationName?: string;
}

export const FeedbackModal: React.FC<FeedbackModalProps> = ({
  isOpen,
  onClose,
  tripPreferenceId,
  destinationName,
}) => {
  const [rating, setRating] = useState<number>(5);
  const [hoverRating, setHoverRating] = useState<number>(0);
  const [category, setCategory] = useState<string>('ITINERARY_PACING');
  const [comments, setComments] = useState<string>('');
  const [submitting, setSubmitting] = useState<boolean>(false);
  const [submitted, setSubmitted] = useState<boolean>(false);

  if (!isOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await tourismApi.submitFeedback({
        tripPreferenceId,
        rating,
        category,
        comments: comments.trim(),
      });
      setSubmitted(true);
      toast.success('Thank you! Feedback recorded for Responsible AI analysis.');
      setTimeout(() => {
        setSubmitted(false);
        onClose();
      }, 1800);
    } catch (err: any) {
      toast.error(err.message || 'Could not record feedback');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/70 backdrop-blur-sm animate-in fade-in duration-200">
      <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl max-w-lg w-full p-6 shadow-2xl space-y-5">
        <div className="flex items-center justify-between border-b border-slate-100 dark:border-slate-800 pb-3">
          <div className="flex items-center gap-2.5">
            <div className="p-2 rounded-xl bg-terracotta-50 dark:bg-terracotta-950/70 text-terracotta-600 dark:text-terracotta-400">
              <MessageSquareHeart className="w-5 h-5" />
            </div>
            <div>
              <h3 className="font-semibold text-lg text-slate-900 dark:text-white">
                Share Traveller Feedback
              </h3>
              <p className="text-xs text-slate-500 dark:text-slate-400">
                Feeds into the Responsible AI quality loop {destinationName ? `for ${destinationName}` : ''}
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-1.5 rounded-lg text-slate-400 hover:text-slate-600 dark:hover:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {submitted ? (
          <div className="py-8 text-center space-y-3">
            <CheckCircle2 className="w-12 h-12 text-emerald-500 mx-auto animate-bounce" />
            <h4 className="font-medium text-slate-900 dark:text-white text-lg">Feedback Received!</h4>
            <p className="text-sm text-slate-500 dark:text-slate-400 max-w-xs mx-auto">
              Your evaluation metrics will help improve pacing, accessibility, and recommendation grounding.
            </p>
          </div>
        ) : (
          <form onSubmit={handleSubmit} className="space-y-4">
            {/* Star Rating */}
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-700 dark:text-slate-300 mb-2">
                Overall Experience Rating
              </label>
              <div className="flex items-center gap-2">
                {[1, 2, 3, 4, 5].map((star) => (
                  <button
                    key={star}
                    type="button"
                    onClick={() => setRating(star)}
                    onMouseEnter={() => setHoverRating(star)}
                    onMouseLeave={() => setHoverRating(0)}
                    className="p-1 transition-transform hover:scale-110 focus:outline-none"
                    aria-label={`Rate ${star} star`}
                  >
                    <Star
                      className={`w-7 h-7 ${
                        (hoverRating || rating) >= star
                          ? 'fill-amber-400 text-amber-400'
                          : 'text-slate-300 dark:text-slate-600'
                      }`}
                    />
                  </button>
                ))}
                <span className="text-sm font-medium text-slate-700 dark:text-slate-300 ml-2">
                  {rating === 5 && '🌟 Exceptional'}
                  {rating === 4 && '👍 Great Pacing'}
                  {rating === 3 && '👌 Satisfactory'}
                  {rating === 2 && '⚠️ Needs Adjustment'}
                  {rating === 1 && '👎 Poor Recommendations'}
                </span>
              </div>
            </div>

            {/* Category Dropdown */}
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-700 dark:text-slate-300 mb-1.5">
                Feedback Dimension
              </label>
              <select
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-lg border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-white text-sm focus:outline-none focus:ring-2 focus:ring-terracotta-500"
              >
                <option value="ITINERARY_PACING">Itinerary Pacing & Timing</option>
                <option value="ACCESSIBILITY">Accessibility & Mobility Accuracy</option>
                <option value="FOOD_DINING">Food & Culinary Recommendations</option>
                <option value="GROUNDING_ACCURACY">Factual Accuracy / Opening Hours</option>
                <option value="GENERAL">General Travel Experience</option>
              </select>
            </div>

            {/* Comments Textarea */}
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-700 dark:text-slate-300 mb-1.5">
                Specific Notes or Observations
              </label>
              <textarea
                value={comments}
                onChange={(e) => setComments(e.target.value)}
                rows={3}
                placeholder="E.g. The morning slot for Amber Fort was perfect to beat the crowd, but afternoon was too rushed..."
                className="w-full px-3.5 py-2 rounded-lg border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-white text-sm placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-terracotta-500"
              />
            </div>

            {/* Actions */}
            <div className="flex justify-end gap-2.5 pt-2">
              <button
                type="button"
                onClick={onClose}
                disabled={submitting}
                className="px-4 py-2 text-sm font-medium rounded-lg text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 transition-colors"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={submitting}
                className="flex items-center gap-2 px-5 py-2 text-sm font-semibold rounded-lg bg-terracotta-600 hover:bg-terracotta-700 text-white shadow-md shadow-terracotta-600/20 transition-all disabled:opacity-50"
              >
                {submitting && <Loader2 className="w-4 h-4 animate-spin" />}
                Submit Evaluation
              </button>
            </div>
          </form>
        )}
      </div>
    </div>
  );
};
