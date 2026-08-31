import React, { useState } from 'react';
import { 
  User, 
  Mail, 
  Phone, 
  ShieldCheck, 
  Key, 
  Coins, 
  Sparkles, 
  CheckCircle2, 
  Sliders, 
  RefreshCw, 
  PlusCircle, 
  MinusCircle,
  AlertCircle
} from 'lucide-react';
import { UserProfile } from '../types';
import { isGeminiKeyConfigured } from '../services/geminiService';

interface ProfileScreenProps {
  profile: UserProfile;
  onUpdateProfile: (updated: Partial<UserProfile>) => void;
  onAdminAddCoins: (amount: number) => void;
  onResetAllData: () => void;
}

export const ProfileScreen: React.FC<ProfileScreenProps> = ({
  profile,
  onUpdateProfile,
  onAdminAddCoins,
  onResetAllData
}) => {
  const [adminCoinInput, setAdminCoinInput] = useState('500');
  const [editName, setEditName] = useState(profile.name);
  const [editEmail, setEditEmail] = useState(profile.email);
  const [saveSuccess, setSaveSuccess] = useState(false);

  const isKeyActive = isGeminiKeyConfigured();

  const handleSaveProfile = () => {
    onUpdateProfile({
      name: editName,
      email: editEmail
    });
    setSaveSuccess(true);
    setTimeout(() => setSaveSuccess(false), 3000);
  };

  return (
    <div className="space-y-8 pb-16">
      
      {/* Header */}
      <div className="pb-4 border-b border-slate-800">
        <div className="flex items-center gap-2 mb-1">
          <span className="px-2.5 py-0.5 rounded-full bg-cyan-500/10 border border-cyan-500/20 text-cyan-400 text-xs font-bold uppercase tracking-wider">
            Creator Identity
          </span>
          <span className="text-xs text-slate-400">Settings & Admin Controls</span>
        </div>
        <h1 className="text-2xl sm:text-3xl font-black text-white">
          Account & Engine Settings
        </h1>
      </div>

      {saveSuccess && (
        <div className="p-4 rounded-2xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-xs font-bold flex items-center gap-2 animate-in fade-in">
          <CheckCircle2 className="w-4 h-4" />
          <span>Profile updated successfully!</span>
        </div>
      )}

      {/* Profile Overview Card */}
      <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-6 sm:p-8 shadow-lg">
        <div className="flex flex-wrap items-center gap-6 mb-6 pb-6 border-b border-slate-800/80">
          <img
            src={profile.avatarUrl}
            alt={profile.name}
            className="w-20 h-20 rounded-3xl object-cover border-2 border-indigo-500 shadow-lg shadow-indigo-500/20"
          />
          <div>
            <div className="flex items-center gap-2 mb-1">
              <h2 className="text-xl sm:text-2xl font-black text-white">{profile.name}</h2>
              <span className="p-1 rounded-full bg-cyan-500/20 text-cyan-400" title="Verified Creator">
                <ShieldCheck className="w-4 h-4" />
              </span>
            </div>
            <p className="text-xs text-slate-400">{profile.email}</p>
            <div className="mt-2 inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-indigo-500/20 text-indigo-300 text-[11px] font-bold border border-indigo-500/30">
              <Sparkles className="w-3 h-3 text-cyan-400" />
              <span>{profile.plan}</span>
            </div>
          </div>
        </div>

        {/* Edit Fields */}
        <div className="grid sm:grid-cols-2 gap-4 mb-6">
          <div>
            <label className="text-xs font-bold text-slate-400 uppercase tracking-wider block mb-1.5">
              Creator Display Name
            </label>
            <div className="relative">
              <User className="w-4 h-4 text-slate-500 absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                value={editName}
                onChange={(e) => setEditName(e.target.value)}
                className="w-full bg-[#090c15] border border-slate-800 rounded-xl pl-10 pr-4 py-2.5 text-xs text-white focus:outline-none focus:border-cyan-500/60"
              />
            </div>
          </div>

          <div>
            <label className="text-xs font-bold text-slate-400 uppercase tracking-wider block mb-1.5">
              Account Email
            </label>
            <div className="relative">
              <Mail className="w-4 h-4 text-slate-500 absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                type="email"
                value={editEmail}
                onChange={(e) => setEditEmail(e.target.value)}
                className="w-full bg-[#090c15] border border-slate-800 rounded-xl pl-10 pr-4 py-2.5 text-xs text-white focus:outline-none focus:border-cyan-500/60"
              />
            </div>
          </div>
        </div>

        <button
          onClick={handleSaveProfile}
          className="px-5 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white font-bold text-xs shadow-md transition"
        >
          Save Profile Details
        </button>
      </div>

      {/* AI Engine & Gemini API Status */}
      <div className="bg-[#0e1424] border border-slate-800 rounded-3xl p-6 shadow-lg space-y-4">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-indigo-500/20 border border-indigo-500/30 flex items-center justify-center text-indigo-400">
            <Key className="w-5 h-5" />
          </div>
          <div>
            <h3 className="font-bold text-base text-white">Gemini API Integration</h3>
            <p className="text-xs text-slate-400">Google AI Studio runtime connection</p>
          </div>
        </div>

        <div className="p-4 rounded-2xl bg-[#090c15] border border-slate-800 flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className={`w-3 h-3 rounded-full ${isKeyActive ? 'bg-emerald-400 animate-pulse' : 'bg-amber-400'}`} />
            <span className="text-xs font-bold text-white">
              {isKeyActive ? 'Gemini 2.5 Flash / Pro Engine Connected' : 'Auto-Adaptive Sandbox Engine Active'}
            </span>
          </div>
          <span className="text-[11px] font-mono text-slate-400">
            {isKeyActive ? 'LIVE' : 'OPTIMIZED'}
          </span>
        </div>
      </div>

      {/* Admin Creator Grants Panel */}
      <div className="bg-[#0e1424] border border-amber-500/30 rounded-3xl p-6 shadow-lg space-y-4">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-amber-500/20 border border-amber-500/30 flex items-center justify-center text-amber-400">
            <Coins className="w-5 h-5" />
          </div>
          <div>
            <h3 className="font-bold text-base text-white">Admin Grant Panel</h3>
            <p className="text-xs text-slate-400">Grant or adjust creator coins for testing</p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <input
            type="number"
            value={adminCoinInput}
            onChange={(e) => setAdminCoinInput(e.target.value)}
            className="w-32 bg-[#090c15] border border-slate-800 rounded-xl px-4 py-2.5 text-xs text-white focus:outline-none focus:border-amber-500"
          />

          <button
            onClick={() => onAdminAddCoins(parseInt(adminCoinInput, 10) || 500)}
            className="px-4 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-xs flex items-center gap-1.5 transition shadow-sm"
          >
            <PlusCircle className="w-3.5 h-3.5" />
            <span>Grant Coins</span>
          </button>

          <button
            onClick={onResetAllData}
            className="px-4 py-2.5 rounded-xl bg-rose-500/10 hover:bg-rose-500/20 border border-rose-500/30 text-rose-400 font-bold text-xs flex items-center gap-1.5 transition ml-auto"
          >
            <RefreshCw className="w-3.5 h-3.5" />
            <span>Reset Demo Storage</span>
          </button>
        </div>
      </div>

    </div>
  );
};
