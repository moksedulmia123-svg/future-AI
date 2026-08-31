import React from 'react';
import { 
  Sparkles, 
  Coins, 
  Layers, 
  Key, 
  ShieldCheck,
  Gift
} from 'lucide-react';
import { UserProfile } from '../types';

interface NavbarProps {
  currentTab: string;
  setCurrentTab: (tab: string) => void;
  profile: UserProfile;
  onOpenWallet: () => void;
  onOpenCheckin: () => void;
  onOpenBonus: () => void;
  isApiKeySet: boolean;
}

export const Navbar: React.FC<NavbarProps> = ({
  currentTab,
  setCurrentTab,
  profile,
  onOpenWallet,
  onOpenCheckin,
  onOpenBonus,
  isApiKeySet
}) => {
  return (
    <header className="sticky top-0 z-40 bg-[#0c101d]/90 backdrop-blur-md border-b border-slate-800/80">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between">
        
        {/* Brand Logo */}
        <div 
          onClick={() => setCurrentTab('home')}
          className="flex items-center gap-3 cursor-pointer group"
        >
          <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-indigo-600 via-indigo-500 to-cyan-400 p-[1.5px] shadow-lg shadow-indigo-500/20 group-hover:scale-105 transition-transform duration-200">
            <div className="w-full h-full bg-[#090c15] rounded-[10px] flex items-center justify-center">
              <Sparkles className="w-5 h-5 text-cyan-400" />
            </div>
          </div>
          <div>
            <div className="flex items-center gap-1.5">
              <span className="font-black text-lg tracking-wider bg-gradient-to-r from-white via-slate-100 to-cyan-400 bg-clip-text text-transparent">
                FUTURE AI
              </span>
              <span className="text-[10px] font-bold px-1.5 py-0.5 rounded-full bg-indigo-500/20 text-indigo-300 border border-indigo-500/30 uppercase tracking-widest">
                PRO
              </span>
            </div>
            <p className="text-[10px] text-slate-400 font-medium tracking-tight">
              Generative Creative Suite
            </p>
          </div>
        </div>

        {/* Desktop Navigation Links */}
        <nav className="hidden lg:flex items-center gap-1 bg-slate-900/60 p-1 rounded-xl border border-slate-800/60">
          <button
            onClick={() => setCurrentTab('home')}
            className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
              currentTab === 'home' 
                ? 'bg-indigo-600 text-white shadow-md shadow-indigo-600/30' 
                : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
            }`}
          >
            Studio Hub
          </button>
          <button
            onClick={() => setCurrentTab('image')}
            className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
              currentTab === 'image' 
                ? 'bg-indigo-600 text-white shadow-md shadow-indigo-600/30' 
                : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
            }`}
          >
            🎨 Image
          </button>
          <button
            onClick={() => setCurrentTab('video')}
            className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
              currentTab === 'video' 
                ? 'bg-indigo-600 text-white shadow-md shadow-indigo-600/30' 
                : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
            }`}
          >
            🎬 Video
          </button>
          <button
            onClick={() => setCurrentTab('voice')}
            className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
              currentTab === 'voice' 
                ? 'bg-indigo-600 text-white shadow-md shadow-indigo-600/30' 
                : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
            }`}
          >
            🎙️ Voice
          </button>
          <button
            onClick={() => setCurrentTab('project')}
            className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
              currentTab === 'project' 
                ? 'bg-indigo-600 text-white shadow-md shadow-indigo-600/30' 
                : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
            }`}
          >
            🏗️ Project
          </button>
          <button
            onClick={() => setCurrentTab('templates')}
            className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
              currentTab === 'templates' 
                ? 'bg-indigo-600 text-white shadow-md shadow-indigo-600/30' 
                : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
            }`}
          >
            ✨ Templates
          </button>
          <button
            onClick={() => setCurrentTab('history')}
            className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
              currentTab === 'history' 
                ? 'bg-indigo-600 text-white shadow-md shadow-indigo-600/30' 
                : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
            }`}
          >
            📁 Vault
          </button>
        </nav>

        {/* Right Actions: Free Coins Claim + Coin Balance Pill + Profile */}
        <div className="flex items-center gap-2.5">
          
          {/* Daily Gift Button */}
          <button
            onClick={onOpenCheckin}
            className="hidden sm:flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-amber-500/10 hover:bg-amber-500/20 border border-amber-500/30 text-amber-400 text-xs font-semibold transition-all"
            title="Daily Streak Check-in"
          >
            <Gift className="w-3.5 h-3.5 animate-bounce text-amber-400" />
            <span>Daily Bonus</span>
          </button>

          {/* Coin Balance Pill */}
          <div 
            onClick={onOpenWallet}
            className="flex items-center gap-2 px-3.5 py-1.5 rounded-xl bg-gradient-to-r from-slate-900 to-indigo-950/80 border border-indigo-500/30 hover:border-cyan-400/60 cursor-pointer shadow-sm transition-all group"
          >
            <div className="w-6 h-6 rounded-lg bg-amber-500/20 flex items-center justify-center text-amber-400 border border-amber-500/30 group-hover:scale-110 transition-transform">
              <Coins className="w-3.5 h-3.5 text-amber-400" />
            </div>
            <div className="flex flex-col items-start leading-none">
              <span className="text-[10px] text-slate-400 font-medium">AI Coins</span>
              <span className="text-xs font-extrabold text-white tracking-wide">
                {profile.coinBalance.toLocaleString()}
              </span>
            </div>
            <span className="w-5 h-5 rounded-full bg-indigo-500 text-white flex items-center justify-center text-xs font-bold shadow-sm shadow-indigo-500/50 group-hover:bg-cyan-500 transition-colors">
              +
            </span>
          </div>

          {/* Profile / Settings Button */}
          <button
            onClick={() => setCurrentTab('profile')}
            className={`w-9 h-9 rounded-xl border flex items-center justify-center overflow-hidden transition-all ${
              currentTab === 'profile'
                ? 'border-cyan-400 ring-2 ring-cyan-400/20 shadow-md shadow-cyan-500/20'
                : 'border-slate-700 hover:border-slate-500 bg-slate-800'
            }`}
            title="User Profile & Settings"
          >
            <img 
              src={profile.avatarUrl} 
              alt={profile.name}
              className="w-full h-full object-cover" 
            />
          </button>
        </div>

      </div>
    </header>
  );
};
