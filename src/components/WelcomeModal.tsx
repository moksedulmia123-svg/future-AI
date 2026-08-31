import React from 'react';
import { Sparkles, Coins, Gift, CheckCircle2 } from 'lucide-react';
import confetti from 'canvas-confetti';

interface WelcomeModalProps {
  isOpen: boolean;
  onClose: () => void;
  onClaim: () => void;
  coinsAmount: number;
}

export const WelcomeModal: React.FC<WelcomeModalProps> = ({
  isOpen,
  onClose,
  onClaim,
  coinsAmount
}) => {
  if (!isOpen) return null;

  const handleClaim = () => {
    try {
      confetti({
        particleCount: 100,
        spread: 70,
        origin: { y: 0.6 }
      });
    } catch {}
    onClaim();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-sm animate-in fade-in duration-200">
      <div className="w-full max-w-md bg-gradient-to-b from-[#151c30] to-[#0d1222] border border-indigo-500/40 rounded-3xl p-6 sm:p-8 shadow-2xl shadow-indigo-500/20 text-center relative overflow-hidden">
        
        {/* Background glow */}
        <div className="absolute -top-24 -left-24 w-48 h-48 bg-cyan-500/20 rounded-full blur-3xl pointer-events-none" />
        <div className="absolute -bottom-24 -right-24 w-48 h-48 bg-indigo-500/20 rounded-full blur-3xl pointer-events-none" />

        {/* Icon Header */}
        <div className="w-20 h-20 mx-auto rounded-3xl bg-gradient-to-tr from-amber-500 to-yellow-300 p-[2px] shadow-lg shadow-amber-500/30 mb-6 animate-bounce">
          <div className="w-full h-full bg-[#0d1222] rounded-[22px] flex items-center justify-center">
            <Gift className="w-10 h-10 text-amber-400" />
          </div>
        </div>

        <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-indigo-500/20 border border-indigo-500/30 text-indigo-300 text-xs font-semibold mb-3">
          <Sparkles className="w-3.5 h-3.5 text-cyan-400" />
          <span>Creator Welcome Reward</span>
        </div>

        <h2 className="text-2xl font-black text-white tracking-tight mb-2">
          Welcome to Future AI! 🎉
        </h2>

        <p className="text-sm text-slate-300 mb-6 leading-relaxed">
          Your account is ready! Claim your starter creator grant to generate 8K photorealistic images, cinematic videos, and full-stack software.
        </p>

        {/* Coin Card Box */}
        <div className="bg-slate-900/90 border border-amber-500/40 rounded-2xl p-4 mb-6 flex items-center justify-center gap-3 shadow-inner">
          <div className="w-10 h-10 rounded-xl bg-amber-500/20 border border-amber-500/40 flex items-center justify-center">
            <Coins className="w-6 h-6 text-amber-400" />
          </div>
          <div className="text-left">
            <span className="text-xs text-slate-400 font-medium block">Claimable Grant</span>
            <span className="text-2xl font-black text-amber-400 tracking-wider">
              +{coinsAmount.toLocaleString()} AI Coins
            </span>
          </div>
        </div>

        <div className="flex flex-col gap-2.5">
          <button
            onClick={handleClaim}
            className="w-full py-3.5 px-6 rounded-xl bg-gradient-to-r from-indigo-600 via-indigo-500 to-cyan-500 hover:from-indigo-500 hover:to-cyan-400 text-white font-bold text-sm tracking-wide shadow-lg shadow-indigo-600/30 transition-all active:scale-[0.98] flex items-center justify-center gap-2"
          >
            <CheckCircle2 className="w-4 h-4 text-white" />
            Claim {coinsAmount.toLocaleString()} Free Coins
          </button>
          
          <button
            onClick={onClose}
            className="py-2 text-xs font-semibold text-slate-400 hover:text-slate-200 transition-colors"
          >
            Dismiss for now
          </button>
        </div>

      </div>
    </div>
  );
};
