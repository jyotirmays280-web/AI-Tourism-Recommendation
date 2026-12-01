import React, { useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import { Navbar } from './components/Navbar';
import { TripPlanner } from './pages/TripPlanner';
import { ItineraryView } from './pages/ItineraryView';
import { AttractionsCatalog } from './pages/AttractionsCatalog';
import { ChatGuide } from './pages/ChatGuide';
import { InsightsDashboard } from './pages/InsightsDashboard';
import { useThemeStore } from './store/useThemeStore';

export const App: React.FC = () => {
  const { isDark } = useThemeStore();

  useEffect(() => {
    if (isDark) {
      document.documentElement.classList.add('dark');
    } else {
      document.documentElement.classList.remove('dark');
    }
  }, [isDark]);

  return (
    <BrowserRouter>
      <div className="min-h-screen flex flex-col bg-[#fcfbf9] text-slate-800 dark:bg-slate-950 dark:text-slate-100 transition-colors">
        <Navbar />
        <main className="flex-1">
          <Routes>
            <Route path="/" element={<TripPlanner />} />
            <Route path="/itinerary" element={<ItineraryView />} />
            <Route path="/attractions" element={<AttractionsCatalog />} />
            <Route path="/chat" element={<ChatGuide />} />
            <Route path="/insights" element={<InsightsDashboard />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </main>
        <footer className="py-4 border-t border-slate-200/80 dark:border-slate-800 text-center text-xs text-slate-400 no-print">
          WanderAI &middot; Spring AI (Gemini 3.5 &amp; PGVector) Tourism Prototype &middot; Designed for Responsible AI
        </footer>
        <Toaster
          position="top-right"
          toastOptions={{
            className: 'text-sm font-medium dark:bg-slate-800 dark:text-white',
            duration: 3500,
          }}
        />
      </div>
    </BrowserRouter>
  );
};

export default App;
