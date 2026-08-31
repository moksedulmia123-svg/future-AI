import React from 'react';
import { Calendar, CheckCircle2, Lock, Sparkles, X, Coins } from 'lucide-react';
import { DailyCheckinDay } from '../types';
import confetti from 'canvas-confetti';

interface DailyCheckinModalProps {
  isOpen: boolean;
  onClose: () => void;
  days: DailyCheckinDay[];
  onClaimToday: () => void;
  canClaim: boolean;
}

export const DailyCheckinModal: React.FC<DailyCheckinModalProps> = ({
  isOpen,
  onClose,
  days,
  onClaimToday,
  canClaim
}) => {
  if (!isOpen) return null;

  const handleClaim = () => {
    try {
      confetti({
        particleCount: 80,
        spread: 60,
        origin: { y: 0.7 }
      });
    } catch {}
    onClaimToday();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-sm animate-in fade-in duration-200">
      <div className="w-full max-w-lg bg-[#0f1424] border border-indigo-500/30 rounded-3xl p-6 sm:p-7 shadow-2xl shadow-indigo-500/20 relative">
        
        {/* Close Button */}
        <button 
          onClick={onClose}
          className="absolute top-4 right-4 p-2 text-slate-400 hover:text-white rounded-xl bg-slate-800/60 hover:bg-slate-800 transition"
        >
          <X className="w-4 h-4" />
        </button>

        {/* Header */}
        <div className="flex items-center gap-3 mb-6">
          <div className="w-12 h-12 rounded-2xl bg-amber-500/20 border border-amber-500/30 flex items-center justify-center text-amber-400">
            <Calendar className="w-6 h-6" />
          </div>
          <div>
            <h3 className="text-xl font-black text-white">Daily Streak Check-in</h3>
            <p className="text-xs text-slate-400">Check in every day to claim bonus AI Coins</p>
          </div>
        </div>

        {/* 7 Days Grid */}
        <div className="grid grid-cols-4 sm:grid-cols-7 gap-2.5 mb-6">
          {days.map((day) => {
            return (
              <div 
                key={day.dayNumber}
                className={`flex flex-col items-center p-3 rounded-2xl border text-center transition-all ${
                  day.isToday && canClaim
                    ? 'bg-gradient-to-b from-indigo-900/60 to-cyan-950/60 border-cyan-400 ring-2 ring-cyan-400/30 scale-105 shadow-md shadow-cyan-500/20'
                    : day.isClaimed
                    ? 'bg-slate-900/80 border-emerald-500/30 text-emerald-400'
                    : 'bg-slate-900/40 border-slate-800 text-slate-400'
                }`}
              >
                <span className="text-[10px] font-bold uppercase tracking-wider mb-1">
                  Day {day.dayNumber}
                </span>

                <div className="my-1.5 flex items-center justify-center">
                  {day.isClaimed ? (
                    <CheckCircle2 className="w-5 h-5 text-emerald-400" />
                  ) : day.isLocked ? (
                    <Lock className="w-4 h-4 text-slate-400" />
                  ) : (
                    <Coins className="w-5 h-5 text-amber-400 animate-pulse" />
                  )}
                </div>

                <span className={`text-xs font-black ${day.isClaimed ? 'text-emerald-400' : 'text-amber-400'}`}>
                  +{day.rewardCoins}
                </span>
              </div>
            );
          })}
        </div>

        {/* Action Button */}
        {canClaim ? (
          <button
            onClick={handleClaim}
            className="w-full py-3.5 px-6 rounded-xl bg-gradient-to-r from-amber-500 via-amber-400 to-yellow-400 hover:from-amber-400 hover:to-yellow-300 text-slate-950 font-black text-sm shadow-lg shadow-amber-500/30 transition-all flex items-center justify-center gap-2"
          >
            <Sparkles className="w-4 h-4" />
            Claim Today's Bonus Coins
          </button>
        ) : (
          <div className="p-3.5 rounded-xl bg-slate-900/60 border border-slate-800 text-center">
            <p className="text-xs font-semibold text-emerald-400 flex items-center justify-center gap-1.5">
              <CheckCircle2 className="w-4 h-4" />
              You've already claimed today's bonus! Come back tomorrow.
            </p>
          </div>
        )}

      </div>
    </div>
  );
};
