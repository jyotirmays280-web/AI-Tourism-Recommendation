import React, { useState, useRef, useEffect } from 'react';
import {
  Send,
  MessageSquare,
  Sparkles,
  Layers,
  AlertTriangle,
  Volume2,
  Trash2,
  Loader2,
  HelpCircle,
  Compass,
} from 'lucide-react';
import { useChatStore } from '../store/useChatStore';
import { usePreferenceStore } from '../store/usePreferenceStore';
import toast from 'react-hot-toast';

const STARTER_PROMPTS = [
  'What is the ideal morning timing to visit Amber Palace and beat the heat?',
  'Are there battery-operated golf carts for seniors at City Palace?',
  'What are the best street food specialties to try near Johari Bazaar?',
  'Is photography allowed inside Hawa Mahal, and are tripods permitted?',
];

export const ChatGuide: React.FC = () => {
  const { messages, isLoading, sendQuery, clearMessages } = useChatStore();
  const { currentPreference } = usePreferenceStore();
  const [question, setQuestion] = useState<string>('');
  const messagesEndRef = useRef<HTMLDivElement>(null);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages, isLoading]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!question.trim() || isLoading) return;
    const q = question.trim();
    setQuestion('');
    try {
      await sendQuery(q, currentPreference?.tripPreferenceId);
    } catch (err: any) {
      toast.error(err.message || 'Chat error');
    }
  };

  const handleStarterClick = (prompt: string) => {
    sendQuery(prompt, currentPreference?.tripPreferenceId);
  };

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 py-6 h-[calc(100vh-5rem)] flex flex-col space-y-4">
      {/* Header bar */}
      <div className="flex items-center justify-between border-b border-slate-200 dark:border-slate-800 pb-3">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-xl bg-terracotta-500 text-white flex items-center justify-center shadow-sm">
            <Sparkles className="w-5 h-5" />
          </div>
          <div>
            <h1 className="font-bold text-lg text-slate-900 dark:text-white flex items-center gap-2">
              Destination AI Companion
              <span className="text-[10px] font-semibold uppercase tracking-wider px-2 py-0.5 rounded-full bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300">
                Grounded RAG
              </span>
            </h1>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Grounded travel advice in English, Hindi, and Hinglish with source citations
            </p>
          </div>
        </div>

        <button
          onClick={clearMessages}
          className="flex items-center gap-1.5 px-3 py-1.5 text-xs font-semibold rounded-lg text-slate-500 hover:text-rose-600 hover:bg-rose-50 dark:hover:bg-slate-800 transition-colors"
          title="Clear Conversation History"
        >
          <Trash2 className="w-3.5 h-3.5" />
          <span className="hidden sm:inline">Clear Chat</span>
        </button>
      </div>

      {/* Message List */}
      <div className="flex-1 overflow-y-auto space-y-4 pr-1">
        {messages.map((msg) => {
          const isUser = msg.sender === 'user';
          return (
            <div
              key={msg.id}
              className={`flex gap-3 ${isUser ? 'justify-end' : 'justify-start'}`}
            >
              {!isUser && (
                <div className="w-8 h-8 rounded-full bg-terracotta-100 dark:bg-terracotta-950 text-terracotta-600 dark:text-terracotta-400 flex items-center justify-center shrink-0 mt-1 shadow-sm font-bold text-xs">
                  AI
                </div>
              )}

              <div
                className={`max-w-[85%] sm:max-w-xl rounded-2xl p-4 space-y-2 text-sm ${
                  isUser
                    ? 'bg-terracotta-600 text-white shadow-md shadow-terracotta-600/20 rounded-br-none'
                    : 'bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 text-slate-800 dark:text-slate-200 shadow-sm rounded-bl-none'
                }`}
              >
                <p className="whitespace-pre-wrap leading-relaxed">{msg.text}</p>

                {/* Responsible AI Low-Confidence Fallback Caveat */}
                {msg.lowConfidence && (
                  <div className="flex items-start gap-2 p-2.5 rounded-xl bg-amber-50 dark:bg-amber-950/60 border border-amber-200 dark:border-amber-800 text-amber-900 dark:text-amber-200 text-xs">
                    <AlertTriangle className="w-4 h-4 text-amber-600 shrink-0 mt-0.5" />
                    <span>
                      <strong>Responsible AI Advisory:</strong> Information synthesized with low confidence scores. Please re-confirm operating hours and tariffs locally.
                    </span>
                  </div>
                )}

                {/* Audio playback if returned */}
                {msg.audioUrl && (
                  <div className="flex items-center gap-2 p-2 rounded-lg bg-slate-50 dark:bg-slate-800 text-xs">
                    <Volume2 className="w-4 h-4 text-terracotta-500 animate-pulse" />
                    <audio controls src={msg.audioUrl} className="h-8 w-full" />
                  </div>
                )}

                {/* Grounded Source Citations */}
                {msg.citations && msg.citations.length > 0 && (
                  <div className="pt-2 border-t border-slate-100 dark:border-slate-800 text-xs space-y-1">
                    <div className="flex items-center gap-1 text-[11px] font-semibold text-slate-500 dark:text-slate-400">
                      <Layers className="w-3 h-3 text-terracotta-500" />
                      <span>Cited Knowledge Chunks:</span>
                    </div>
                    <div className="flex flex-wrap gap-1">
                      {msg.citations.map((c) => (
                        <span
                          key={c}
                          className="px-2 py-0.5 rounded bg-slate-100 dark:bg-slate-800 font-mono text-[10px] text-slate-600 dark:text-slate-400 border border-slate-200 dark:border-slate-700"
                        >
                          {c}
                        </span>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            </div>
          );
        })}

        {isLoading && (
          <div className="flex gap-3 justify-start">
            <div className="w-8 h-8 rounded-full bg-terracotta-100 dark:bg-terracotta-950 text-terracotta-600 dark:text-terracotta-400 flex items-center justify-center shrink-0 shadow-sm font-bold text-xs animate-pulse">
              AI
            </div>
            <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-4 shadow-sm flex items-center gap-2 text-xs text-slate-500">
              <Loader2 className="w-4 h-4 animate-spin text-terracotta-600" />
              <span>Searching PGVector tourism knowledge chunks &amp; drafting response...</span>
            </div>
          </div>
        )}

        <div ref={messagesEndRef} />
      </div>

      {/* Starter Prompts when conversation is short */}
      {messages.length <= 2 && (
        <div className="space-y-1.5 pt-1">
          <p className="text-[11px] font-semibold uppercase tracking-wider text-slate-400">Suggested Questions:</p>
          <div className="flex flex-wrap gap-1.5">
            {STARTER_PROMPTS.map((prompt) => (
              <button
                key={prompt}
                onClick={() => handleStarterClick(prompt)}
                className="px-3 py-1.5 rounded-xl text-xs bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 hover:border-terracotta-500 text-slate-700 dark:text-slate-300 transition-all text-left truncate max-w-xs sm:max-w-none shadow-2xs"
              >
                "{prompt}"
              </button>
            ))}
          </div>
        </div>
      )}

      {/* Chat Input Bar */}
      <form onSubmit={handleSubmit} className="relative">
        <input
          type="text"
          value={question}
          onChange={(e) => setQuestion(e.target.value)}
          placeholder="Ask anything about monuments, timings, local food, or accessibility..."
          className="w-full pl-4 pr-12 py-3.5 rounded-2xl border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 text-slate-900 dark:text-white text-sm focus:ring-2 focus:ring-terracotta-500 focus:outline-none shadow-sm"
          disabled={isLoading}
        />
        <button
          type="submit"
          disabled={!question.trim() || isLoading}
          className="absolute right-2 top-1/2 -translate-y-1/2 p-2 rounded-xl bg-terracotta-600 hover:bg-terracotta-700 text-white disabled:opacity-40 transition-all shadow-sm"
          aria-label="Send message"
        >
          <Send className="w-4 h-4" />
        </button>
      </form>
    </div>
  );
};
