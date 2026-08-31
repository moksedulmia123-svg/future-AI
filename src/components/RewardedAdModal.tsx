import React, { useState, useEffect } from 'react';
import { Tv, Sparkles, X, CheckCircle2, Play, Volume2, Shield } from 'lucide-react';

interface RewardedAdModalProps {
  isOpen: boolean;
  onClose: () => void;
  onRewardClaimed: (coins: number) => void;
}

export const RewardedAdModal: React.FC<RewardedAdModalProps> = ({
  isOpen,
  onClose,
  onRewardClaimed
}) => {
  const [timeLeft, setTimeLeft] = useState(10);
  const [isPlaying, setIsPlaying] = useState(false);
  const [isCompleted, setIsCompleted] = useState(false);

  useEffect(() => {
    if (isOpen) {
      setTimeLeft(10);
      setIsPlaying(true);
      setIsCompleted(false);
    }
  }, [isOpen]);

  useEffect(() => {
    let timer: any;
    if (isOpen && isPlaying && timeLeft > 0) {
      timer = setInterval(() => {
        setTimeLeft((prev) => {
          if (prev <= 1) {
            setIsPlaying(false);
            setIsCompleted(true);
            return 0;
          }
          return prev - 1;
        });
      }, 1000);
    }
    return () => clearInterval(timer);
  }, [isOpen, isPlaying, timeLeft]);

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/85 backdrop-blur-md animate-in fade-in duration-200">
      <div className="w-full max-w-lg bg-[#0b0f19] border border-cyan-500/40 rounded-3xl p-6 shadow-2xl shadow-cyan-500/20 text-center relative overflow-hidden">
        
        {/* Header Bar */}
        <div className="flex items-center justify-between pb-4 border-b border-slate-800 mb-4">
          <div className="flex items-center gap-2">
            <span className="px-2.5 py-0.5 rounded-md bg-amber-500/20 border border-amber-500/30 text-amber-300 text-[11px] font-bold uppercase tracking-wider">
              Sponsor Reward Ad
            </span>
            <span className="text-xs text-slate-400 font-medium">Future AI Partner</span>
          </div>

          <div className="flex items-center gap-2">
            {isCompleted ? (
              <button 
                onClick={onClose}
                className="p-1.5 rounded-lg bg-slate-800 text-slate-400 hover:text-white transition"
              >
                <X className="w-4 h-4" />
              </button>
            ) : (
              <span className="text-xs font-mono font-bold text-cyan-400 bg-slate-900 px-2.5 py-1 rounded-lg border border-slate-800">
                Reward in {timeLeft}s
              </span>
            )}
          </div>
        </div>

        {/* Video Simulation Player */}
        <div className="relative aspect-video rounded-2xl bg-gradient-to-br from-slate-900 via-indigo-950 to-slate-900 border border-slate-800 overflow-hidden flex flex-col items-center justify-center p-6 mb-5">
          <div className="absolute inset-0 opacity-20 bg-[radial-gradient(#6366f1_1px,transparent_1px)] [background-size:16px_16px]" />
          
          <div className="w-16 h-16 rounded-2xl bg-gradient-to-tr from-cyan-500 to-indigo-500 flex items-center justify-center text-white mb-3 shadow-lg shadow-cyan-500/30 animate-pulse">
            <Tv className="w-8 h-8" />
          </div>

          <h4 className="text-lg font-black text-white mb-1">
            Cloud Scale & GPU AI Compute
          </h4>
          <p className="text-xs text-slate-300 max-w-sm mb-4">
            Next-generation accelerated infrastructure for instant video and image diffusion models.
          </p>

          <div className="w-full max-w-xs bg-slate-800 rounded-full h-1.5 overflow-hidden">
            <div 
              className="bg-gradient-to-r from-cyan-400 to-indigo-500 h-full transition-all duration-1000 ease-linear"
              style={{ width: `${((10 - timeLeft) / 10) * 100}%` }}
            />
          </div>
        </div>

        {/* Status & Claim Button */}
        {isCompleted ? (
          <div className="animate-in zoom-in-95 duration-200">
            <div className="p-3.5 rounded-2xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-xs font-semibold mb-4 flex items-center justify-center gap-2">
              <CheckCircle2 className="w-4 h-4" />
              Sponsor video completed! Your reward is ready.
            </div>
            <button
              onClick={() => {
                onRewardClaimed(10);
                onClose();
              }}
              className="w-full py-3.5 px-6 rounded-xl bg-gradient-to-r from-emerald-600 via-teal-500 to-cyan-500 hover:from-emerald-500 text-white font-bold text-sm shadow-lg shadow-emerald-500/30 transition-all flex items-center justify-center gap-2"
            >
              <Sparkles className="w-4 h-4" />
              Claim +10 AI Coins
            </button>
          </div>
        ) : (
          <p className="text-xs text-slate-400">
            Please watch the full sponsor clip to credit +10 AI Coins to your wallet.
          </p>
        )}

      </div>
    </div>
  );
};
