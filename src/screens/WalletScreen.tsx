import React, { useState } from 'react';
import { 
  Coins, 
  Sparkles, 
  Gift, 
  Tv, 
  TrendingUp, 
  ShieldCheck, 
  CheckCircle2, 
  Clock, 
  ArrowUpRight, 
  ArrowDownLeft, 
  PlusCircle,
  CreditCard,
  Flame
} from 'lucide-react';
import { CoinPackage, CoinTransactionEntity, UserProfile } from '../types';
import confetti from 'canvas-confetti';

interface WalletScreenProps {
  profile: UserProfile;
  transactions: CoinTransactionEntity[];
  onOpenCheckin: () => void;
  onOpenRewardedAd: () => void;
  onAddCoins: (amount: number, category: any, title: string, reason: string) => void;
}

export const WalletScreen: React.FC<WalletScreenProps> = ({
  profile,
  transactions,
  onOpenCheckin,
  onOpenRewardedAd,
  onAddCoins
}) => {
  const [isPurchasing, setIsPurchasing] = useState<string | null>(null);
  const [successToast, setSuccessToast] = useState<string | null>(null);

  const packages: CoinPackage[] = [
    { id: 'pkg_starter', coins: 500, bonusCoins: 50, priceUsd: '$4.99', badge: 'Starter Pack' },
    { id: 'pkg_creator', coins: 1200, bonusCoins: 200, priceUsd: '$9.99', badge: 'Most Popular', isPopular: true },
    { id: 'pkg_pro', coins: 3500, bonusCoins: 750, priceUsd: '$24.99', badge: 'Best Value' },
    { id: 'pkg_studio', coins: 8000, bonusCoins: 2000, priceUsd: '$49.99', badge: 'Studio Mega Tier' }
  ];

  const handlePurchase = (pkg: CoinPackage) => {
    setIsPurchasing(pkg.id);
    setTimeout(() => {
      const totalCoins = pkg.coins + pkg.bonusCoins;
      onAddCoins(totalCoins, 'PURCHASE', `${pkg.badge} Refill`, `Purchased ${pkg.coins} + ${pkg.bonusCoins} Bonus Coins for ${pkg.priceUsd}`);
      setIsPurchasing(null);
      
      try {
        confetti({
          particleCount: 120,
          spread: 80,
          origin: { y: 0.6 }
        });
      } catch {}

      setSuccessToast(`Successfully purchased ${totalCoins.toLocaleString()} AI Coins!`);
      setTimeout(() => setSuccessToast(null), 4000);
    }, 800);
  };

  return (
    <div className="space-y-8 pb-16">
      
      {/* Header */}
      <div className="pb-4 border-b border-slate-800">
        <div className="flex items-center gap-2 mb-1">
          <span className="px-2.5 py-0.5 rounded-full bg-amber-500/10 border border-amber-500/20 text-amber-400 text-xs font-bold uppercase tracking-wider">
            Creator Economy
          </span>
          <span className="text-xs text-slate-400">Coins, Streaks & Rewards</span>
        </div>
        <h1 className="text-2xl sm:text-3xl font-black text-white">
          AI Coin Wallet & Economy
        </h1>
      </div>

      {successToast && (
        <div className="p-4 rounded-2xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-xs font-bold flex items-center gap-2 animate-in fade-in">
          <CheckCircle2 className="w-5 h-5" />
          <span>{successToast}</span>
        </div>
      )}

      {/* Hero Balance Card */}
      <div className="relative rounded-3xl overflow-hidden bg-gradient-to-br from-[#1b1e36] via-[#11162b] to-[#0a0d1a] border border-indigo-500/40 p-6 sm:p-8 shadow-2xl shadow-indigo-500/20">
        <div className="absolute -top-20 -right-20 w-60 h-60 bg-amber-500/15 rounded-full blur-3xl pointer-events-none" />
        
        <div className="flex flex-wrap items-center justify-between gap-6">
          <div>
            <span className="text-xs font-bold text-slate-400 uppercase tracking-wider block mb-1">
              Available Creator Balance
            </span>
            <div className="flex items-center gap-3">
              <div className="w-12 h-12 rounded-2xl bg-amber-500/20 border border-amber-500/30 flex items-center justify-center text-amber-400">
                <Coins className="w-7 h-7" />
              </div>
              <div>
                <span className="text-3xl sm:text-4xl font-black text-white tracking-tight">
                  {profile.coinBalance.toLocaleString()}
                </span>
                <span className="text-xs font-bold text-amber-400 ml-2">AI Coins</span>
              </div>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <button
              onClick={onOpenCheckin}
              className="px-4 py-2.5 rounded-xl bg-amber-500/20 hover:bg-amber-500/30 border border-amber-500/40 text-amber-300 font-bold text-xs transition flex items-center gap-1.5"
            >
              <Gift className="w-4 h-4 text-amber-400" />
              <span>Daily Streak</span>
            </button>

            <button
              onClick={onOpenRewardedAd}
              className="px-4 py-2.5 rounded-xl bg-cyan-500/20 hover:bg-cyan-500/30 border border-cyan-500/40 text-cyan-300 font-bold text-xs transition flex items-center gap-1.5"
            >
              <Tv className="w-4 h-4 text-cyan-400" />
              <span>Watch Ad (+10 Coins)</span>
            </button>
          </div>
        </div>

        {/* Stats strip */}
        <div className="mt-8 pt-6 border-t border-slate-800/80 grid grid-cols-3 gap-4 text-center sm:text-left">
          <div>
            <span className="text-[11px] text-slate-400 block">Total Spent</span>
            <span className="text-sm font-bold text-slate-200">
              {profile.totalCoinsSpent.toLocaleString()} Coins
            </span>
          </div>
          <div>
            <span className="text-[11px] text-slate-400 block">Total Earned</span>
            <span className="text-sm font-bold text-emerald-400">
              +{profile.totalCoinsEarned.toLocaleString()} Coins
            </span>
          </div>
          <div>
            <span className="text-[11px] text-slate-400 block">Welcome Grants</span>
            <span className="text-sm font-bold text-indigo-400">
              {profile.totalBonusCoins.toLocaleString()} Coins
            </span>
          </div>
        </div>
      </div>

      {/* Coin Packages Section */}
      <div>
        <div className="flex items-center justify-between mb-4">
          <div>
            <h2 className="text-xl font-black text-white">AI Coin Top-Up Packages</h2>
            <p className="text-xs text-slate-400">Instant credit with simulated zero-friction creator checkout</p>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 sm:gap-6">
          {packages.map((pkg) => {
            const isSelected = isPurchasing === pkg.id;
            return (
              <div
                key={pkg.id}
                className={`relative bg-[#0e1424] border rounded-3xl p-6 flex flex-col justify-between transition-all duration-200 hover:-translate-y-1 ${
                  pkg.isPopular
                    ? 'border-indigo-500/80 ring-2 ring-indigo-500/20 shadow-xl shadow-indigo-500/10'
                    : 'border-slate-800 hover:border-slate-700'
                }`}
              >
                {pkg.badge && (
                  <span className={`absolute -top-3 left-6 px-3 py-0.5 rounded-full text-[10px] font-bold uppercase tracking-wider ${
                    pkg.isPopular
                      ? 'bg-gradient-to-r from-indigo-500 to-cyan-400 text-white shadow-md'
                      : 'bg-slate-800 text-slate-300 border border-slate-700'
                  }`}>
                    {pkg.badge}
                  </span>
                )}

                <div className="mt-2">
                  <div className="flex items-center gap-2 mb-3">
                    <Coins className="w-5 h-5 text-amber-400" />
                    <span className="text-2xl font-black text-white">
                      {pkg.coins.toLocaleString()}
                    </span>
                  </div>

                  <div className="p-2.5 rounded-xl bg-slate-900 border border-slate-800 text-xs font-semibold text-emerald-400 mb-4">
                    +{pkg.bonusCoins.toLocaleString()} Bonus Coins Included
                  </div>

                  <span className="text-2xl font-extrabold text-white block mb-6">
                    {pkg.priceUsd}
                  </span>
                </div>

                <button
                  onClick={() => handlePurchase(pkg)}
                  disabled={Boolean(isPurchasing)}
                  className={`w-full py-3 px-4 rounded-xl text-xs font-bold transition flex items-center justify-center gap-2 ${
                    pkg.isPopular
                      ? 'bg-gradient-to-r from-indigo-600 to-cyan-500 hover:from-indigo-500 text-white shadow-md shadow-indigo-600/30'
                      : 'bg-slate-800 hover:bg-slate-700 text-white'
                  }`}
                >
                  <CreditCard className="w-3.5 h-3.5" />
                  <span>{isSelected ? 'Processing...' : `Get ${pkg.coins + pkg.bonusCoins} Coins`}</span>
                </button>
              </div>
            );
          })}
        </div>
      </div>

      {/* Transaction History Ledger */}
      <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-6 shadow-lg">
        <div className="flex items-center justify-between mb-4">
          <div className="flex items-center gap-2">
            <Clock className="w-4 h-4 text-cyan-400" />
            <h2 className="text-lg font-black text-white">Coin Transaction Ledger</h2>
          </div>
          <span className="text-xs text-slate-400">{transactions.length} records</span>
        </div>

        <div className="space-y-3">
          {transactions.map((tx) => {
            const isAdd = tx.amount > 0;
            return (
              <div
                key={tx.id}
                className="p-3.5 rounded-2xl bg-[#090c15] border border-slate-800/80 flex items-center justify-between gap-4"
              >
                <div className="flex items-center gap-3">
                  <div className={`w-9 h-9 rounded-xl flex items-center justify-center ${
                    isAdd ? 'bg-emerald-500/10 text-emerald-400' : 'bg-rose-500/10 text-rose-400'
                  }`}>
                    {isAdd ? <ArrowDownLeft className="w-4 h-4" /> : <ArrowUpRight className="w-4 h-4" />}
                  </div>
                  <div>
                    <h4 className="text-xs font-bold text-white">{tx.title}</h4>
                    <p className="text-[11px] text-slate-400">{tx.reason}</p>
                  </div>
                </div>

                <div className="text-right">
                  <span className={`text-xs font-black ${isAdd ? 'text-emerald-400' : 'text-rose-400'}`}>
                    {isAdd ? `+${tx.amount}` : `-${Math.abs(tx.amount)}`}
                  </span>
                  <span className="text-[10px] text-slate-400 block">
                    {new Date(tx.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                  </span>
                </div>
              </div>
            );
          })}
        </div>
      </div>

    </div>
  );
};
