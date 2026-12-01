/// <reference types="vite/client" />

declare module 'lucide-react' {
  import * as React from 'react';
  export interface LucideProps extends React.SVGProps<SVGSVGElement> {
    size?: string | number;
    color?: string;
    strokeWidth?: string | number;
    className?: string;
  }
  export type LucideIcon = React.FC<LucideProps>;

  export const Compass: LucideIcon;
  export const MapPin: LucideIcon;
  export const CalendarDays: LucideIcon;
  export const MessageSquare: LucideIcon;
  export const Sparkles: LucideIcon;
  export const BarChart3: LucideIcon;
  export const Moon: LucideIcon;
  export const Sun: LucideIcon;
  export const Menu: LucideIcon;
  export const X: LucideIcon;
  export const KeyRound: LucideIcon;
  export const Star: LucideIcon;
  export const MessageSquareHeart: LucideIcon;
  export const CheckCircle2: LucideIcon;
  export const Loader2: LucideIcon;
  export const Calendar: LucideIcon;
  export const Users: LucideIcon;
  export const Wallet: LucideIcon;
  export const Accessibility: LucideIcon;
  export const Languages: LucideIcon;
  export const ArrowRight: LucideIcon;
  export const Check: LucideIcon;
  export const Clock: LucideIcon;
  export const HeartHandshake: LucideIcon;
  export const Layers: LucideIcon;
  export const Printer: LucideIcon;
  export const Copy: LucideIcon;
  export const SlidersHorizontal: LucideIcon;
  export const AlertTriangle: LucideIcon;
  export const ChevronDown: LucideIcon;
  export const ChevronUp: LucideIcon;
  export const Search: LucideIcon;
  export const Filter: LucideIcon;
  export const AlertCircle: LucideIcon;
  export const Send: LucideIcon;
  export const Volume2: LucideIcon;
  export const Trash2: LucideIcon;
  export const HelpCircle: LucideIcon;
  export const RotateCcw: LucideIcon;
  export const ShieldCheck: LucideIcon;
  export const TrendingUp: LucideIcon;
  export const Activity: LucideIcon;
}
