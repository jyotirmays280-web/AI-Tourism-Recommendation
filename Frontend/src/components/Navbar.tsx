import React, { useState } from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import {
  Compass,
  MapPin,
  CalendarDays,
  MessageSquare,
  Sparkles,
  BarChart3,
  Moon,
  Sun,
  Menu,
  X,
  KeyRound,
} from 'lucide-react';
import { useThemeStore } from '../store/useThemeStore';
import { usePreferenceStore } from '../store/usePreferenceStore';
import toast from 'react-hot-toast';

export const Navbar: React.FC = () => {
  const { isDark, toggleTheme } = useThemeStore();
  const { apiKey, setApiKey } = usePreferenceStore();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [keyModalOpen, setKeyModalOpen] = useState(false);
  const [tempKey, setTempKey] = useState(apiKey);
  const location = useLocation();

  const navLinks = [
    { to: '/', label: 'Plan Journey', icon: Compass },
    { to: '/itinerary', label: 'Itinerary Canvas', icon: CalendarDays },
    { to: '/attractions', label: 'Explore Places', icon: MapPin },
    { to: '/chat', label: 'AI Companion', icon: MessageSquare },
    { to: '/insights', label: 'Responsible AI', icon: BarChart3 },
  ];

  const handleSaveKey = () => {
    setApiKey(tempKey.trim() || 'demo-tourism-key');
    setKeyModalOpen(false);
    toast.success('API Key updated successfully');
  };

  return (
    <header className="sticky top-0 z-40 bg-white/80 dark:bg-slate-900/80 backdrop-blur-md border-b border-slate-200/80 dark:border-slate-800 transition-colors">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          {/* Brand Logo */}
          <NavLink to="/" className="flex items-center gap-2.5 group">
            <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-terracotta-600 via-amber-500 to-terracotta-400 flex items-center justify-center text-white shadow-md shadow-terracotta-500/20 group-hover:scale-105 transition-transform duration-200">
              <Compass className="w-5 h-5 transition-transform group-hover:rotate-45 duration-300" />
            </div>
            <div>
              <div className="flex items-center gap-1.5">
                <span className="font-bold text-lg tracking-tight bg-gradient-to-r from-slate-900 via-terracotta-700 to-amber-600 dark:from-white dark:to-terracotta-300 bg-clip-text text-transparent">
                  WanderAI
                </span>
                <span className="text-[10px] font-semibold uppercase tracking-wider px-1.5 py-0.5 rounded-full bg-terracotta-100 text-terracotta-800 dark:bg-terracotta-950 dark:text-terracotta-300 border border-terracotta-200/60 dark:border-terracotta-800/60">
                  Prototype
                </span>
              </div>
              <p className="text-[11px] text-slate-500 dark:text-slate-400 font-medium -mt-0.5">
                Spring AI &middot; Gemini &middot; PGVector
              </p>
            </div>
          </NavLink>

          {/* Desktop Nav Items */}
          <nav className="hidden md:flex items-center space-x-1 lg:space-x-2">
            {navLinks.map((item) => {
              const Icon = item.icon;
              const isActive = location.pathname === item.to;
              return (
                <NavLink
                  key={item.to}
                  to={item.to}
                  className={({ isActive }) =>
                    `flex items-center gap-2 px-3.5 py-2 rounded-lg text-sm font-medium transition-all duration-150 ${
                      isActive
                        ? 'bg-terracotta-50 text-terracotta-700 dark:bg-terracotta-950/70 dark:text-terracotta-300 font-semibold shadow-sm'
                        : 'text-slate-600 hover:text-slate-900 hover:bg-slate-100/70 dark:text-slate-400 dark:hover:text-slate-100 dark:hover:bg-slate-800/60'
                    }`
                  }
                >
                  <Icon className={`w-4 h-4 ${isActive ? 'text-terracotta-600 dark:text-terracotta-400' : ''}`} />
                  {item.label}
                </NavLink>
              );
            })}
          </nav>

          {/* Actions: Theme Toggle, API Key Modal, Mobile Menu */}
          <div className="flex items-center gap-2">
            {/* API Key gate badge button */}
            <button
              onClick={() => setKeyModalOpen(true)}
              className="hidden sm:flex items-center gap-1.5 px-2.5 py-1.5 text-xs font-medium rounded-lg text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800 border border-slate-200 dark:border-slate-800 transition-colors"
              title="Configure X-API-KEY header"
              aria-label="Configure API Key"
            >
              <KeyRound className="w-3.5 h-3.5 text-terracotta-500" />
              <span className="hidden lg:inline">Key:</span>
              <span className="font-mono text-[11px] max-w-[80px] truncate">{apiKey}</span>
            </button>

            {/* Dark / Light Toggle */}
            <button
              onClick={toggleTheme}
              className="p-2 rounded-lg text-slate-500 hover:text-slate-800 dark:text-slate-400 dark:hover:text-slate-100 hover:bg-slate-100 dark:hover:bg-slate-800 transition-colors"
              aria-label="Toggle theme mode"
            >
              {isDark ? <Sun className="w-4 h-4 text-amber-400" /> : <Moon className="w-4 h-4 text-slate-600" />}
            </button>

            {/* Mobile Hamburger Button */}
            <button
              onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
              className="md:hidden p-2 rounded-lg text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800 focus:outline-none"
              aria-label="Open mobile menu"
            >
              {mobileMenuOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
            </button>
          </div>
        </div>
      </div>

      {/* Mobile Off-canvas Navigation Drawer */}
      {mobileMenuOpen && (
        <div className="md:hidden border-b border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 px-4 pt-2 pb-4 space-y-1">
          {navLinks.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                onClick={() => setMobileMenuOpen(false)}
                className={({ isActive }) =>
                  `flex items-center gap-3 px-3 py-2.5 rounded-lg text-base font-medium transition-colors ${
                    isActive
                      ? 'bg-terracotta-50 text-terracotta-700 dark:bg-terracotta-950 dark:text-terracotta-300 font-semibold'
                      : 'text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800'
                  }`
                }
              >
                <Icon className="w-5 h-5 text-terracotta-500" />
                {item.label}
              </NavLink>
            );
          })}
          <div className="pt-2 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between text-xs text-slate-500">
            <span>Security Header:</span>
            <button
              onClick={() => {
                setMobileMenuOpen(false);
                setKeyModalOpen(true);
              }}
              className="text-terracotta-600 dark:text-terracotta-400 font-mono underline"
            >
              {apiKey}
            </button>
          </div>
        </div>
      )}

      {/* API Key Settings Modal */}
      {keyModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm animate-in fade-in duration-150">
          <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl max-w-md w-full p-6 shadow-2xl space-y-4">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <KeyRound className="w-5 h-5 text-terracotta-600" />
                <h3 className="font-semibold text-lg text-slate-900 dark:text-white">API Key Gateway</h3>
              </div>
              <button
                onClick={() => setKeyModalOpen(false)}
                className="text-slate-400 hover:text-slate-600 dark:hover:text-slate-200"
              >
                <X className="w-5 h-5" />
              </button>
            </div>
            <p className="text-sm text-slate-600 dark:text-slate-400">
              The backend prototype validates requests with an <code className="px-1.5 py-0.5 rounded bg-slate-100 dark:bg-slate-800 text-xs text-terracotta-600 dark:text-terracotta-400 font-mono">X-API-KEY</code> header. Default is <span className="font-mono font-medium">demo-tourism-key</span>.
            </p>
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-700 dark:text-slate-300 mb-1.5">
                X-API-KEY Value
              </label>
              <input
                type="text"
                value={tempKey}
                onChange={(e) => setTempKey(e.target.value)}
                placeholder="demo-tourism-key"
                className="w-full px-3.5 py-2.5 rounded-lg border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-white font-mono text-sm focus:outline-none focus:ring-2 focus:ring-terracotta-500"
              />
            </div>
            <div className="flex justify-end gap-2.5 pt-2">
              <button
                type="button"
                onClick={() => setKeyModalOpen(false)}
                className="px-4 py-2 text-sm font-medium rounded-lg text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={handleSaveKey}
                className="px-4 py-2 text-sm font-medium rounded-lg bg-terracotta-600 hover:bg-terracotta-700 text-white shadow-sm"
              >
                Save Header
              </button>
            </div>
          </div>
        </div>
      )}
    </header>
  );
};
